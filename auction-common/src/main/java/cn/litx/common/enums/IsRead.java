package cn.litx.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum IsRead {

    UNREAD(0, "未读"),
    READ(1, "已读");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;

    IsRead(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @JsonCreator
    public static IsRead fromCode(Integer code) {
        if (code == null) return null;
        for (IsRead r : values()) {
            if (r.code == code) return r;
        }
        throw new IllegalArgumentException("Unknown IsRead code: " + code);
    }
}
