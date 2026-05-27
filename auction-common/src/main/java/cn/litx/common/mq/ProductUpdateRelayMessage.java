package cn.litx.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateRelayMessage implements Serializable {

    private String action; // ADD / UPDATE / DELETE

    private Long productId;
    private String name;
    private Long categoryId;
    private String description;
    private String images;
    private BigDecimal startPrice;
    private BigDecimal currentPrice;
    private BigDecimal deposit;
    private BigDecimal bidIncrement;
    private Integer delaySeconds;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
