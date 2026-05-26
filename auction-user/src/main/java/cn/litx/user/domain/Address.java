package cn.litx.user.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_address")
public class Address extends BaseEntity {

    private Long userId;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private Integer isDefault;
}
