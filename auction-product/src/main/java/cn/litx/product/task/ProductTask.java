package cn.litx.product.task;

import cn.litx.common.enums.ProductStatus;
import cn.litx.product.domain.Product;
import cn.litx.product.service.ProductService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductTask {

    private final ProductService productService;

    /**
     * 1s检查一次待开始的商品，如果到达开始时间则修改为“竞拍中”
     */
    @Scheduled(fixedDelay = 1000)
    public void checkProductStart() {
        log.info("开始检查待开始的商品状态...");
        
        LocalDateTime now = LocalDateTime.now();
        
        // 查询所有状态为 0 (待开始) 且开始时间 <= 当前时间的商品
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, ProductStatus.PENDING)
               .le(Product::getStartTime, now);
        
        List<Product> products = productService.list(wrapper);
        
        if (!products.isEmpty()) {
            for (Product product : products) {
                product.setStatus(ProductStatus.ON_AUCTION);
                productService.updateById(product);
                log.info("商品 {} 已到达开始时间，状态已更新为竞拍中", product.getName());
            }
        }
    }
}
