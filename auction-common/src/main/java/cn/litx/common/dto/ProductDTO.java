package cn.litx.common.dto;

import cn.litx.common.enums.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品信息 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品信息传输对象")
public class ProductDTO implements Serializable {
    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "起拍价")
    private BigDecimal startPrice;

    @Schema(description = "当前最高价")
    private BigDecimal currentPrice;

    @Schema(description = "保证金金额")
    private BigDecimal deposit;

    @Schema(description = "加价幅度")
    private BigDecimal bidIncrement;

    @Schema(description = "延迟周期(秒)")
    private Integer delaySeconds;

    @Schema(description = "竞拍开始时间")
    private LocalDateTime startTime;

    @Schema(description = "竞拍结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态: 0-待开始, 1-竞拍中, 2-已成交, 3-已流拍, 4-已下架")
    private ProductStatus status;

    @Schema(description = "竞拍人数")
    private Integer bidderCount;

    @Schema(description = "出价次数")
    private Integer bidCount;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "收藏数")
    private Integer favoriteCount;
}
