package cn.litx.common.api;

import cn.litx.common.dto.ProductDTO;
import cn.litx.common.utils.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "auction-product", path = "/product")
public interface ProductClient {

    @GetMapping("/{id}")
    Result<ProductDTO> getProductDetail(@PathVariable("id") Long id);

    @PostMapping("/updatePrice")
    Result<Void> updateCurrentPrice(@RequestParam("productId") Long productId, @RequestParam("price") BigDecimal price);

    @PostMapping("/updateStatus")
    Result<Void> updateStatus(@RequestParam("productId") Long productId, @RequestParam("status") Integer status);

    @PostMapping("/updateEndTime")
    Result<Void> updateEndTime(@RequestParam("productId") Long productId, @RequestParam("endTimeMillis") Long endTimeMillis);

    @GetMapping("/listByStatus")
    Result<List<ProductDTO>> listByStatus(@RequestParam("status") Integer status);

    @PostMapping("/incrementStat")
    Result<Void> incrementStat(@RequestParam("productId") Long productId,
                               @RequestParam("field") String field,
                               @RequestParam(value = "delta", defaultValue = "1") Integer delta);
}
