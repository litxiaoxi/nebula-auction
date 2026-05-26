package cn.litx.bid.controller;

import cn.litx.bid.domain.BidRecord;
import cn.litx.bid.service.BidService;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.OperationLogMessage;
import cn.litx.common.utils.IPUtil;
import cn.litx.common.utils.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "竞拍出价管理")
@RestController
@RequestMapping("/bid")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    private HttpServletRequest request;

    @Operation(summary = "参与竞拍出价")
    @PostMapping("/doBid")
    public Result<Void> doBid(@RequestParam("productId") Long productId, 
                              @RequestHeader("userId") Long userId, 
                              @RequestParam("bidPrice") BigDecimal bidPrice) {
        Result<Void> result = bidService.doBid(productId, userId, bidPrice);
        if (result.getCode() == 200) {
            try {
                rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_OPERATION_LOG,
                        new OperationLogMessage(userId, "用户#" + userId, "竞拍出价",
                                "对商品 #" + productId + " 出价 ¥" + bidPrice.toPlainString(),
                                productId, "Product", IPUtil.getClientIP(request)));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    @Operation(summary = "查询商品出价记录")
    @GetMapping("/records")
    public Result<List<BidRecord>> listRecords(@RequestParam("productId") Long productId) {
        return Result.success(bidService.listRecordsWithNickname(productId));
    }

    @Operation(summary = "查询我的出价记录")
    @GetMapping("/myRecords")
    public Result<List<BidRecord>> myRecords(@RequestHeader("userId") Long userId) {
        LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidRecord::getUserId, userId)
                .orderByDesc(BidRecord::getBidTime);
        return Result.success(bidService.list(wrapper));
    }
}
