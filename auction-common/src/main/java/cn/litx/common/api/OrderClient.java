package cn.litx.common.api;

import cn.litx.common.utils.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "auction-order", path = "/order")
public interface OrderClient {

    @PostMapping("/create")
    Result<Void> createOrder(@RequestParam("productId") Long productId,
                             @RequestParam("userId") Long userId,
                             @RequestParam("payAmount") BigDecimal payAmount,
                             @RequestParam("depositAmount") BigDecimal depositAmount);
}
