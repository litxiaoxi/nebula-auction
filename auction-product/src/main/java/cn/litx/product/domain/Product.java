package cn.litx.product.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.litx.common.enums.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拍卖商品实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
@Schema(description = "拍卖商品")
public class Product extends BaseEntity {

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "商品图片(OSS路径)")
    private String images;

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

    /**
     * 状态: 0-待开始, 1-竞拍中, 2-已成交, 3-已流拍, 4-已下架
     */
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
