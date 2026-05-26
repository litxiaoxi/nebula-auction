package cn.litx.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum NoticeType {

    SYSTEM(0, "系统通知"),
    BID_WIN(1, "竞拍成功"),
    DEPOSIT_REFUND(2, "保证金退还");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;

    NoticeType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @JsonCreator
    public static NoticeType fromCode(Integer code) {
        if (code == null) return null;
        for (NoticeType t : values()) {
            if (t.code == code) return t;
        }
        throw new IllegalArgumentException("Unknown NoticeType code: " + code);
    }
}
