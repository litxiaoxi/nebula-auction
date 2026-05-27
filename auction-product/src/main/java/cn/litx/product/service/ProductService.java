package cn.litx.product.service;

import cn.litx.common.enums.ProductStatus;
import cn.litx.product.domain.Product;
import cn.litx.product.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    public int calcStatus(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        if (startTime != null && now.isBefore(startTime)) {
            return ProductStatus.PENDING.getCode();
        }
        return ProductStatus.ON_AUCTION.getCode();
    }

    public List<Product> listProducts(Long categoryId, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, ProductStatus.fromCode(status));
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return this.list(wrapper);
    }

    public Map<String, Object> listProductsPage(Long categoryId, Integer status, String name, int page, int pageSize, String sortField, String sortOrder) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, ProductStatus.fromCode(status));
        }
        if (name != null && !name.isBlank()) {
            wrapper.like(Product::getName, name);
        }

        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        if ("viewCount".equals(sortField)) {
            if (asc) {
                wrapper.orderByAsc(Product::getViewCount);
            } else {
                wrapper.orderByDesc(Product::getViewCount);
            }
        } else if ("favoriteCount".equals(sortField)) {
            if (asc) {
                wrapper.orderByAsc(Product::getFavoriteCount);
            } else {
                wrapper.orderByDesc(Product::getFavoriteCount);
            }
        } else {
            if (asc) {
                wrapper.orderByAsc(Product::getCreateTime);
            } else {
                wrapper.orderByDesc(Product::getCreateTime);
            }
        }

        Page<Product> p = new Page<>(page, pageSize);
        Page<Product> result = this.page(p, wrapper);

        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", result.getCurrent());
        map.put("pageSize", result.getSize());
        return map;
    }

    public boolean updateEndTime(Long productId, Long endTimeMillis) {
        LocalDateTime newEndTime = Instant.ofEpochMilli(endTimeMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Product::getId, productId)
               .and(w -> w.isNull(Product::getEndTime).or().lt(Product::getEndTime, newEndTime))
               .set(Product::getEndTime, newEndTime);

        return this.update(wrapper);
    }

    public void incrementStat(Long productId, String field, Integer delta) {
        if (productId == null || delta == null) return;

        String column;
        switch (field) {
            case "bidderCount":  column = "bidder_count";  break;
            case "bidCount":     column = "bid_count";     break;
            case "viewCount":    column = "view_count";    break;
            case "favoriteCount": column = "favorite_count"; break;
            default: return;
        }

        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Product::getId, productId)
               .setSql(column + " = COALESCE(" + column + ", 0) + " + delta);
        this.update(wrapper);
    }
}
