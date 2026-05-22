package cn.litx.product.controller;

import cn.litx.common.utils.Result;
import cn.litx.product.domain.Category;
import cn.litx.product.service.CategoryService;
import cn.litx.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品分类管理", description = "提供分类的 CRUD 功能")
@RestController
@RequestMapping("/product/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @Operation(summary = "查询所有分类")
    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.list());
    }

    @Operation(summary = "添加分类 (管理员)")
    @PostMapping("/admin/add")
    public Result<Void> add(@RequestHeader(value = "role", required = false) String role, @RequestBody Category category) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        categoryService.save(category);
        return Result.success();
    }

    @Operation(summary = "修改分类 (管理员)")
    @PutMapping("/admin/update")
    public Result<Void> update(@RequestHeader(value = "role", required = false) String role, @RequestBody Category category) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        categoryService.updateById(category);
        return Result.success();
    }

    @Operation(summary = "删除分类 (管理员)")
    @DeleteMapping("/admin/delete/{id}")
    public Result<Void> delete(@RequestHeader(value = "role", required = false) String role, @PathVariable("id") Long id) {
        if (!"1".equals(role)) {
            return Result.error("无权限");
        }
        Long cnt = productService.lambdaQuery().eq(cn.litx.product.domain.Product::getCategoryId, id).count();
        if (cnt != null && cnt > 0) {
            return Result.error("该分类下存在商品，无法删除");
        }
        categoryService.removeById(id);
        return Result.success();
    }
}
