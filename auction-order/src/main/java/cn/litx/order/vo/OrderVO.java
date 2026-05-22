package cn.litx.order.vo;

import cn.litx.order.domain.AuctionOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "订单视图对象（含商品名称）")
public class OrderVO extends AuctionOrder {

    @Schema(description = "商品名称")
    private String productName;
}
