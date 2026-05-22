package cn.litx.user.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_log")
@Schema(description = "用户操作日志")
public class OperationLog extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名/昵称")
    private String username;

    @Schema(description = "操作类型")
    private String operation;

    @Schema(description = "操作描述")
    private String description;

    @Schema(description = "目标ID")
    private Long targetId;

    @Schema(description = "目标类型")
    private String targetType;

    @Schema(description = "操作IP")
    private String ipAddress;
}
