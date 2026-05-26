package cn.litx.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ProductStatus {

    PENDING(0, "待开始"),
    ON_AUCTION(1, "竞拍中"),
    SOLD(2, "已成交"),
    UNSOLD(3, "已流拍"),
    WITHDRAWN(4, "已下架");

    @EnumValue
    @JsonValue
    private final int code;
    private final String desc;

    ProductStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @JsonCreator
    public static ProductStatus fromCode(Integer code) {
        if (code == null) return null;
        for (ProductStatus s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("Unknown ProductStatus code: " + code);
    }
}
