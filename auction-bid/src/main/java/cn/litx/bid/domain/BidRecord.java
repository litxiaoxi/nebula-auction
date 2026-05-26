package cn.litx.bid.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 竞拍记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bid_record")
@Schema(description = "竞拍出价记录")
public class BidRecord extends BaseEntity {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    @TableField(exist = false)
    private String nickname;

    @Schema(description = "出价金额")
    private BigDecimal bidPrice;

    @Schema(description = "出价时间")
    private LocalDateTime bidTime;
}
