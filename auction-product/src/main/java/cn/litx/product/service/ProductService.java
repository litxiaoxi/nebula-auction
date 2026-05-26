package cn.litx.product.service;

import cn.litx.common.enums.ProductStatus;
import cn.litx.product.domain.Product;
import cn.litx.product.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
        Product product = this.getById(productId);
        if (product == null) return false;

        LocalDateTime newEndTime = Instant.ofEpochMilli(endTimeMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        if (product.getEndTime() == null || product.getEndTime().isBefore(newEndTime)) {
            product.setEndTime(newEndTime);
            return this.updateById(product);
        }
        return true;
    }

    public void incrementStat(Long productId, String field, Integer delta) {
        Product product = this.getById(productId);
        if (product == null || delta == null) return;
        int d = delta;
        switch (field) {
            case "bidderCount":
                product.setBidderCount((product.getBidderCount() == null ? 0 : product.getBidderCount()) + d);
                break;
            case "bidCount":
                product.setBidCount((product.getBidCount() == null ? 0 : product.getBidCount()) + d);
                break;
            case "viewCount":
                product.setViewCount((product.getViewCount() == null ? 0 : product.getViewCount()) + d);
                break;
            case "favoriteCount":
                product.setFavoriteCount((product.getFavoriteCount() == null ? 0 : product.getFavoriteCount()) + d);
                break;
            default: return;
        }
        this.updateById(product);
    }
}
