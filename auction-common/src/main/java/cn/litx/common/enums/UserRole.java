package cn.litx.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum UserRole {

    USER(0, "普通用户"),
    ADMIN(1, "管理员");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;

    UserRole(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @JsonCreator
    public static UserRole fromCode(Integer code) {
        if (code == null) return null;
        for (UserRole r : values()) {
            if (r.code == code) return r;
        }
        throw new IllegalArgumentException("Unknown UserRole code: " + code);
    }
}
