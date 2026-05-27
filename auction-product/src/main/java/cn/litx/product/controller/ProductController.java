package cn.litx.product.controller;

import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.OperationLogMessage;
import cn.litx.common.mq.ProductUpdateRelayMessage;
import cn.litx.common.enums.ProductStatus;
import cn.litx.common.utils.IPUtil;
import cn.litx.common.utils.Result;
import cn.litx.product.domain.Product;
import cn.litx.product.service.OSSService;
import cn.litx.product.service.ProductService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "拍卖商品管理", description = "提供商品的 CRUD、图片上传及主界面查询功能")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final OSSService ossService;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    private HttpServletRequest request;

    @Operation(summary = "图片上传到 OSS")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String url = ossService.upload(file);
        return Result.success(url);
    }

    @Operation(summary = "查询商品列表 (主界面使用，支持分页、模糊搜索、状态筛选、排序)")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "状态: 0-待开始, 1-竞拍中, 2-已成交, 3-已流拍") @RequestParam(required = false) Integer status,
            @Parameter(description = "商品名称模糊搜索") @RequestParam(required = false) String name,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "12") int pageSize,
            @Parameter(description = "排序字段: createTime/viewCount/favoriteCount") @RequestParam(required = false) String sortField,
            @Parameter(description = "排序方式: asc/desc") @RequestParam(defaultValue = "desc") String sortOrder) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 48);
        return Result.success(productService.listProductsPage(categoryId, status, name, safePage, safeSize, sortField, sortOrder));
    }

    @Operation(summary = "查询商品详情")
    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable("id") Long id) {
        return Result.success(productService.getById(id));
    }

    @Operation(summary = "更新商品价格 (内部调用)")
    @PostMapping("/updatePrice")
    public Result<Void> updatePrice(@RequestParam("productId") Long productId, @RequestParam("price") BigDecimal price) {
        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Product::getId, productId).set(Product::getCurrentPrice, price);
        productService.update(wrapper);
        return Result.success();
    }

    @Operation(summary = "更新商品状态 (内部调用)")
    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestParam("productId") Long productId, @RequestParam("status") Integer status) {
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        product.setStatus(ProductStatus.fromCode(status));
        productService.updateById(product);
        return Result.success();
    }

    @Operation(summary = "更新商品结束时间 (内部调用)")
    @PostMapping("/updateEndTime")
    public Result<Void> updateEndTime(@RequestParam("productId") Long productId, @RequestParam("endTimeMillis") Long endTimeMillis) {
        boolean ok = productService.updateEndTime(productId, endTimeMillis);
        return ok ? Result.success() : Result.error("商品不存在");
    }

    @Operation(summary = "根据状态查询商品列表 (内部调用)")
    @GetMapping("/listByStatus")
    public Result<List<Product>> listByStatus(@RequestParam("status") Integer status) {
        return Result.success(productService.listProducts(null, status));
    }

    @Operation(summary = "增量更新商品统计字段 (内部调用)")
    @PostMapping("/incrementStat")
    public Result<Void> incrementStat(@RequestParam("productId") Long productId,
                                       @RequestParam("field") String field,
                                       @RequestParam(value = "delta", defaultValue = "1") Integer delta) {
        productService.incrementStat(productId, field, delta);
        return Result.success();
    }

    // --- 管理员功能 ---

    @Operation(summary = "添加商品 (管理员)")
    @PostMapping("/admin/add")
    public Result<Void> add(@RequestHeader(value = "role", required = false) String role, @RequestBody Product product) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        if (product.getStartTime() == null || product.getEndTime() == null) {
            return Result.error("开始时间和结束时间不能为空");
        }
        product.setCurrentPrice(product.getStartPrice());
        product.setStatus(ProductStatus.fromCode(productService.calcStatus(product.getStartTime(), product.getEndTime())));
        productService.save(product);
        logOp("添加商品", "添加了商品 「" + product.getName() + "」", product.getId(), "Product");
        sendProductUpdateRelay(product, "ADD");
        return Result.success();
    }

    @Operation(summary = "修改商品 (管理员)")
    @PutMapping("/admin/update")
    public Result<Void> update(@RequestHeader(value = "role", required = false) String role, @RequestBody Product product) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        if (product.getId() == null) {
            return Result.error("商品ID不能为空");
        }
        Product db = productService.getById(product.getId());
        if (db == null) {
            return Result.error("商品不存在");
        }
        if (product.getStartTime() == null || product.getEndTime() == null) {
            return Result.error("开始时间和结束时间不能为空");
        }
        Integer dbStatusCode = db.getStatus() != null ? db.getStatus().getCode() : null;
        if (dbStatusCode != null && (dbStatusCode == 2 || dbStatusCode == 4)) {
            product.setStatus(db.getStatus());
        } else {
            product.setStatus(ProductStatus.fromCode(productService.calcStatus(product.getStartTime(), product.getEndTime())));
        }
        productService.updateById(product);
        logOp("修改商品", "修改了商品 「" + product.getName() + "」", product.getId(), "Product");
        Product updated = productService.getById(product.getId());
        if (updated != null) {
            sendProductUpdateRelay(updated, "UPDATE");
        }
        return Result.success();
    }

    @Operation(summary = "删除商品 (管理员)")
    @DeleteMapping("/admin/delete/{id}")
    public Result<Void> delete(@RequestHeader(value = "role", required = false) String role, @PathVariable("id") Long id) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        Product db = productService.getById(id);
        String name = db != null ? db.getName() : "#" + id;
        productService.removeById(id);
        logOp("删除商品", "删除了商品 「" + name + "」", id, "Product");
        Product deleteRelay = new Product();
        deleteRelay.setId(id);
        sendProductUpdateRelay(deleteRelay, "DELETE");
        return Result.success();
    }

    private void logOp(String operation, String description, Long targetId, String targetType) {
        try {
            String operatorIdStr = request.getHeader("userId");
            Long operatorId = operatorIdStr != null ? Long.valueOf(operatorIdStr) : 0L;
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_OPERATION_LOG,
                    new OperationLogMessage(operatorId, "管理员", operation, description,
                            targetId, targetType, IPUtil.getClientIP(request)));
        } catch (Exception ignored) {
        }
    }

    private void sendProductUpdateRelay(Product product, String action) {
        try {
            ProductUpdateRelayMessage relay = new ProductUpdateRelayMessage();
            relay.setAction(action);
            relay.setProductId(product.getId());
            relay.setName(product.getName());
            relay.setCategoryId(product.getCategoryId());
            relay.setDescription(product.getDescription());
            relay.setImages(product.getImages());
            relay.setStartPrice(product.getStartPrice());
            relay.setCurrentPrice(product.getCurrentPrice());
            relay.setDeposit(product.getDeposit());
            relay.setBidIncrement(product.getBidIncrement());
            relay.setDelaySeconds(product.getDelaySeconds());
            relay.setStartTime(product.getStartTime());
            relay.setEndTime(product.getEndTime());
            relay.setStatus(product.getStatus() != null ? product.getStatus().getCode() : null);

            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_PRODUCT_UPDATE_RELAY, relay);
        } catch (Exception ignored) {
        }
    }
}
