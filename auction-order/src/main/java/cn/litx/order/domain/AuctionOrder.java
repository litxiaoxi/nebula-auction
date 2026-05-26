package cn.litx.order.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.litx.common.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 竞拍订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auction_order")
@Schema(description = "竞拍订单")
public class AuctionOrder extends BaseEntity {

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "买家ID")
    private Long buyerId;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @Schema(description = "保证金金额")
    private BigDecimal depositAmount;

    /**
     * 状态: 0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已关闭
     */
    @Schema(description = "状态: 0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已关闭")
    private OrderStatus status;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "快递公司")
    private String carrier;

    @Schema(description = "快递单号")
    private String trackingNo;
}
