package cn.litx.order.task;

import cn.litx.common.enums.OrderStatus;
import cn.litx.order.domain.AuctionOrder;
import cn.litx.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class OrderTask {

    @Autowired
    private OrderService orderService;

    /**
     * 每 5 分钟检查一次过期未支付订单 (超过 24 小时)
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void closeExpiredOrders() {
        log.info("开始检查过期未支付订单...");
        
        LocalDateTime expirationTime = LocalDateTime.now().minusHours(24);
        
        List<AuctionOrder> expiredOrders = orderService.lambdaQuery()
                .eq(AuctionOrder::getStatus, OrderStatus.UNPAID)
                .lt(AuctionOrder::getCreateTime, expirationTime)
                .list();
        
        for (AuctionOrder order : expiredOrders) {
            log.info("关闭过期订单: {}", order.getOrderSn());
            orderService.closeOrder(order.getId(), false);
        }
    }

    /**
     * 每 10 分钟检查已发货超过 7 天的订单，自动确认收货
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void autoConfirmReceipt() {
        log.info("开始检查超期未确认收货订单...");

        LocalDateTime deadline = LocalDateTime.now().minusDays(7);

        List<AuctionOrder> shippedOrders = orderService.lambdaQuery()
                .eq(AuctionOrder::getStatus, OrderStatus.SHIPPED)
                .isNotNull(AuctionOrder::getShipTime)
                .lt(AuctionOrder::getShipTime, deadline)
                .list();

        for (AuctionOrder order : shippedOrders) {
            log.info("自动确认收货: {}", order.getOrderSn());
            order.setStatus(OrderStatus.COMPLETED);
            orderService.updateById(order);
        }

        if (!shippedOrders.isEmpty()) {
            log.info("自动确认收货完成，共处理 {} 笔订单", shippedOrders.size());
        }
    }
}
