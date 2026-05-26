package cn.litx.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum BalanceScene {

    RECHARGE(0, "充值"),
    DEDUCT(1, "系统扣减"),
    REFUND(2, "系统增加"),
    WITHDRAW(3, "提现");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;

    BalanceScene(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @JsonCreator
    public static BalanceScene fromCode(Integer code) {
        if (code == null) return null;
        for (BalanceScene s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("Unknown BalanceScene code: " + code);
    }
}
