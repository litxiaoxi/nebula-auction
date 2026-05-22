package cn.litx.common.api;

import cn.litx.common.dto.EmailDTO;
import cn.litx.common.utils.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "auction-notice", path = "/notice")
public interface NoticeClient {
    @PostMapping("/sendEmail")
    Result<Void> sendEmail(@RequestBody EmailDTO emailDTO);

    @PostMapping("/save")
    Result<Void> save(@RequestBody Map<String, Object> notification);
}
