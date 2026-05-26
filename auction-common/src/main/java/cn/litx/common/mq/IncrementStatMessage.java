package cn.litx.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncrementStatMessage implements Serializable {
    private Long productId;
    private String field;
    private Integer delta;
}
