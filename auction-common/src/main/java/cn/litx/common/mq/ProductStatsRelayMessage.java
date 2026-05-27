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
public class ProductStatsRelayMessage implements Serializable {

    private Long productId;

    private Integer bidCount;
    private Integer bidderCount;
    private Integer viewCount;
    private Integer favoriteCount;

    private BigDecimal currentPrice;
    private LocalDateTime endTime;
}
