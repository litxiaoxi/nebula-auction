package cn.litx.notice.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.litx.common.enums.IsRead;
import cn.litx.common.enums.NoticeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
@Schema(description = "站内通知记录")
public class Notification extends BaseEntity {

    @Schema(description = "接收用户ID")
    private Long userId;

    @Schema(description = "通知标题")
    private String title;

    @Schema(description = "通知内容")
    private String content;

    @Schema(description = "类型: 0-系统通知, 1-竞拍成功, 2-保证金退还")
    private NoticeType type;

    @Schema(description = "是否已读: 0-未读, 1-已读")
    private IsRead isRead;
}
