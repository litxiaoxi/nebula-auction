package cn.litx.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeMessage implements Serializable {
    private Long id;
    private Long userId;
    private String userEmail;
    private String nickname;
    private String title;
    private String content;
    private Integer type;
    private Integer isRead;
    private String createTime;
}
