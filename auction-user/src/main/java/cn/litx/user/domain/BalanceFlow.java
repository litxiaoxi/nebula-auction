package cn.litx.user.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.litx.common.enums.BalanceScene;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("balance_flow")
@Schema(description = "余额流水")
public class BalanceFlow extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "变动金额(正为增加,负为减少)")
    private BigDecimal changeAmount;

    @Schema(description = "变动前余额")
    private BigDecimal balanceBefore;

    @Schema(description = "变动后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "场景: 0-充值, 1-系统扣减, 2-系统增加")
    private BalanceScene scene;

    @Schema(description = "关联业务ID(可选)")
    private Long refId;

    @Schema(description = "关联业务编号(可选)")
    private String refSn;

    @Schema(description = "备注")
    private String remark;
}
