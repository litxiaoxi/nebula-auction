package cn.litx.order.controller;

import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.OperationLogMessage;
import cn.litx.common.utils.IPUtil;
import cn.litx.common.utils.Result;
import cn.litx.order.domain.AuctionOrder;
import cn.litx.order.dto.OrderAddressDTO;
import cn.litx.order.service.OrderService;
import cn.litx.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "订单管理")
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private HttpServletRequest request;

    @Operation(summary = "生成订单 (内部调用)")
    @PostMapping("/create")
    public Result<Void> createOrder(@RequestParam("productId") Long productId,
                                   @RequestParam("userId") Long userId,
                                   @RequestParam("payAmount") BigDecimal payAmount,
                                   @RequestParam("depositAmount") BigDecimal depositAmount) {
        return orderService.createOrder(productId, userId, payAmount, depositAmount);
    }

    @Operation(summary = "支付订单")
    @PostMapping("/pay/{id}")
    public Result<Void> payOrder(@PathVariable("id") Long id, @RequestHeader("userId") Long userId) {
        AuctionOrder order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        if (!order.getBuyerId().equals(userId)) return Result.error("无权支付他人订单");
        Result<Void> result = orderService.payOrder(id);
        if (result.getCode() == 200) {
            try {
                rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_OPERATION_LOG,
                        new OperationLogMessage(userId, "用户#" + userId, "支付订单",
                                "支付了订单 #" + id, id, "Order", IPUtil.getClientIP(request)));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    @Operation(summary = "查询我的订单")
    @GetMapping("/my")
    public Result<List<OrderVO>> getMyOrders(@RequestHeader("userId") Long userId) {
        return Result.success(orderService.getMyOrdersWithProductName(userId));
    }

    @Operation(summary = "管理员发货")
    @PostMapping("/ship/{id}")
    public Result<Void> shipOrder(@RequestHeader(value = "role", required = false) String role,
                                  @PathVariable("id") Long id,
                                  @RequestParam("carrier") String carrier,
                                  @RequestParam("trackingNo") String trackingNo) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        Result<Void> result = orderService.shipOrder(id, carrier, trackingNo);
        if (result.getCode() == 200) {
            try {
                String operatorIdStr = request.getHeader("userId");
                Long operatorId = operatorIdStr != null ? Long.valueOf(operatorIdStr) : 0L;
                rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_OPERATION_LOG,
                        new OperationLogMessage(operatorId, "管理员", "发货",
                                "对订单 #" + id + " 发货 [" + carrier + " " + trackingNo + "]",
                                id, "Order", IPUtil.getClientIP(request)));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    @Operation(summary = "填写收货地址")
    @PutMapping("/address/{id}")
    public Result<Void> updateAddress(@PathVariable("id") Long id,
                                      @RequestHeader("userId") Long userId,
                                      @RequestBody OrderAddressDTO dto) {
        return orderService.updateAddress(id, userId, dto);
    }

    @Operation(summary = "确认收货")
    @PostMapping("/confirm/{id}")
    public Result<Void> confirmReceipt(@PathVariable("id") Long id, @RequestHeader("userId") Long userId) {
        Result<Void> result = orderService.confirmReceipt(id, userId);
        if (result.getCode() == 200) {
            try {
                rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_OPERATION_LOG,
                        new OperationLogMessage(userId, "用户#" + userId, "确认收货",
                                "确认收货了订单 #" + id, id, "Order", IPUtil.getClientIP(request)));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    @Operation(summary = "所有订单 (管理员用)")
    @GetMapping("/list")
    public Result<List<OrderVO>> listAllOrders(@RequestHeader(value = "role", required = false) String role) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        return Result.success(orderService.getAllOrdersWithProductName());
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderById(@PathVariable("id") Long id) {
        return Result.success(orderService.getOrderVOById(id));
    }
}
