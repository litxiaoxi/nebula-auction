package cn.litx.order.service;

import cn.litx.common.mq.NoticeMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.api.ProductClient;
import cn.litx.common.api.UserClient;
import cn.litx.common.dto.ProductDTO;
import cn.litx.common.dto.UserDTO;
import cn.litx.common.utils.Result;
import cn.litx.common.enums.IsRead;
import cn.litx.common.enums.NoticeType;
import cn.litx.common.enums.OrderStatus;
import cn.litx.order.domain.AuctionOrder;
import cn.litx.order.dto.OrderAddressDTO;
import cn.litx.order.mapper.AuctionOrderMapper;
import cn.litx.order.vo.OrderVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService extends ServiceImpl<AuctionOrderMapper, AuctionOrder> {

    @Autowired
    private ProductClient productClient;

    @Autowired
    private UserClient userClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 生成订单 (竞拍成功后调用)
     */
    @Transactional
    public Result<Void> createOrder(Long productId, Long userId, BigDecimal payAmount, BigDecimal depositAmount) {
        AuctionOrder existed = this.lambdaQuery()
                .eq(AuctionOrder::getProductId, productId)
                .eq(AuctionOrder::getBuyerId, userId)
                .ne(AuctionOrder::getStatus, OrderStatus.CLOSED)
                .last("LIMIT 1")
                .one();
        if (existed != null) {
            return Result.success();
        }

        AuctionOrder order = new AuctionOrder();
        order.setOrderSn("ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        order.setProductId(productId);
        order.setBuyerId(userId);
        order.setPayAmount(payAmount);
        order.setDepositAmount(depositAmount);
        order.setStatus(OrderStatus.UNPAID);
        this.save(order);
        return Result.success();
    }

    /**
     * 支付订单
     */
    @Transactional
    public Result<Void> payOrder(Long orderId) {
        AuctionOrder order = this.getById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != OrderStatus.UNPAID) return Result.error("订单状态异常");

        // 1. 先扣减成交价全额，产生流水记录"某订单支付扣款"
        Result<Void> payResult = userClient.reduceBalance(
                order.getBuyerId(),
                order.getPayAmount(),
                1,
                order.getId(),
                order.getOrderSn(),
                "支付订单：" + order.getOrderSn()
        );
        
        if (payResult.getCode() != 200) {
            return Result.error("支付失败：" + payResult.getMsg());
        }

        // 2. 退还保证金，产生流水记录"某商品保证金退还"
        String productName = String.valueOf(order.getProductId());
        Result<ProductDTO> productResult = productClient.getProductDetail(order.getProductId());
        if (productResult.getCode() == 200 && productResult.getData() != null && productResult.getData().getName() != null) {
            productName = productResult.getData().getName();
        }
        
        Result<Void> refundResult = userClient.addBalance(
                order.getBuyerId(),
                order.getDepositAmount(),
                2,
                order.getId(),
                order.getOrderSn(),
                "保证金退还 商品：" + productName
        );
        
        if (refundResult.getCode() != 200) {
            return Result.error("退还保证金失败：" + refundResult.getMsg());
        }

        // 3. 更新订单状态
        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);

        // 4. 发送支付成功通知 (MQ异步)
        Result<UserDTO> userResult = userClient.getUserInfo(order.getBuyerId());
        if (userResult.getCode() == 200 && userResult.getData() != null) {
            UserDTO buyer = userResult.getData();
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_NOTICE,
                    NoticeMessage.builder()
                            .userId(order.getBuyerId())
                            .userEmail(buyer.getEmail())
                            .title("【订单支付成功】您的竞拍订单已支付")
                            .content("尊敬的" + buyer.getNickname() + "，您的订单 " + order.getOrderSn() + " 已成功支付。支付金额：" + order.getPayAmount() + " 元，保证金 " + order.getDepositAmount() + " 元已退还至余额。我们将尽快为您安排发货。")
                            .type(NoticeType.SYSTEM.getCode())
                            .isRead(IsRead.UNREAD.getCode())
                            .build());
        }

        return Result.success();
    }

    /**
     * 发货
     */
    public Result<Void> shipOrder(Long orderId, String carrier, String trackingNo) {
        AuctionOrder order = this.getById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (order.getReceiverAddress() == null || order.getReceiverAddress().isBlank()) {
            return Result.error("用户未填写收货地址，无法发货");
        }
        if (carrier == null || carrier.isBlank()) {
            return Result.error("快递公司不能为空");
        }
        if (trackingNo == null || trackingNo.isBlank()) {
            return Result.error("快递单号不能为空");
        }

        boolean isFirstShip;
        if (order.getStatus() == OrderStatus.PAID) {
            isFirstShip = true;
            order.setStatus(OrderStatus.SHIPPED);
            order.setShipTime(LocalDateTime.now());
        } else if (order.getStatus() == OrderStatus.SHIPPED) {
            isFirstShip = false;
        } else {
            return Result.error("订单状态不可发货/修改物流");
        }

        order.setCarrier(carrier);
        order.setTrackingNo(trackingNo);
        this.updateById(order);

        String productName = String.valueOf(order.getProductId());
        Result<ProductDTO> productResult = productClient.getProductDetail(order.getProductId());
        if (productResult.getCode() == 200 && productResult.getData() != null && productResult.getData().getName() != null) {
            productName = productResult.getData().getName();
        }

        Result<UserDTO> userResult = userClient.getUserInfo(order.getBuyerId());
        if (userResult.getCode() == 200 && userResult.getData() != null) {
            UserDTO buyer = userResult.getData();
            String title = isFirstShip ? "【订单已发货】请注意查收" : "【物流信息更新】请注意查收";
            String content = "尊敬的" + buyer.getNickname() + "，您的订单 " + order.getOrderSn() + " " + (isFirstShip ? "已发货" : "物流信息已更新") + "，商品：" + productName + "，快递公司：" + carrier + "，快递单号：" + trackingNo + "。";

            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_NOTICE,
                    NoticeMessage.builder()
                            .userId(order.getBuyerId())
                            .userEmail(buyer.getEmail())
                            .title(title)
                            .content(content)
                            .type(NoticeType.SYSTEM.getCode())
                            .isRead(IsRead.UNREAD.getCode())
                            .build());
        }
        return Result.success();
    }

    @Transactional
    public Result<Void> updateAddress(Long orderId, Long userId, OrderAddressDTO dto) {
        AuctionOrder order = this.getById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!order.getBuyerId().equals(userId)) return Result.error("无权操作他人订单");
        if (order.getStatus() != OrderStatus.PAID) return Result.error("仅已支付且未发货订单可填写/修改收货地址");

        if (dto == null) return Result.error("参数不能为空");
        if (dto.getReceiverName() == null || dto.getReceiverName().isBlank()) return Result.error("收货人姓名不能为空");
        if (dto.getReceiverPhone() == null || dto.getReceiverPhone().isBlank()) return Result.error("收货人手机号不能为空");
        if (dto.getReceiverAddress() == null || dto.getReceiverAddress().isBlank()) return Result.error("收货地址不能为空");

        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        this.updateById(order);
        return Result.success();
    }

    /**
     * 关闭订单并退还保证金
     */
    @Transactional
    public Result<Void> closeOrder(Long orderId, boolean refundDeposit) {
        AuctionOrder order = this.getById(orderId);
        if (order == null || order.getStatus() != OrderStatus.UNPAID) return Result.error("订单无法关闭");

        order.setStatus(OrderStatus.CLOSED);
        this.updateById(order);

        if (refundDeposit) {
            userClient.addBalance(
                    order.getBuyerId(),
                    order.getDepositAmount(),
                    2,
                    order.getId(),
                    order.getOrderSn(),
                    "保证金退还：" + order.getOrderSn()
            );
        }
        return Result.success();
    }

    /**
     * 确认收货
     */
    public Result<Void> confirmReceipt(Long orderId, Long userId) {
        AuctionOrder order = this.getById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!order.getBuyerId().equals(userId)) return Result.error("无权操作他人订单");
        if (order.getStatus() != OrderStatus.SHIPPED) return Result.error("仅已发货订单可确认收货");
        order.setStatus(OrderStatus.COMPLETED);
        this.updateById(order);
        return Result.success();
    }

    public List<OrderVO> getMyOrdersWithProductName(Long userId) {
        List<AuctionOrder> orders = this.lambdaQuery().eq(AuctionOrder::getBuyerId, userId).list();
        return enrichWithProductName(orders);
    }

    public List<OrderVO> getAllOrdersWithProductName() {
        List<AuctionOrder> orders = this.list();
        return enrichWithProductName(orders);
    }

    public OrderVO getOrderVOById(Long id) {
        AuctionOrder order = this.getById(id);
        if (order == null) return null;
        return enrichSingleWithProductName(order);
    }

    private List<OrderVO> enrichWithProductName(List<AuctionOrder> orders) {
        return orders.stream().map(this::enrichSingleWithProductName).collect(Collectors.toList());
    }

    private OrderVO enrichSingleWithProductName(AuctionOrder order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        try {
            Result<ProductDTO> result = productClient.getProductDetail(order.getProductId());
            if (result.getCode() == 200 && result.getData() != null) {
                vo.setProductName(result.getData().getName());
            }
        } catch (Exception e) {
            vo.setProductName(String.valueOf(order.getProductId()));
        }
        return vo;
    }
}
