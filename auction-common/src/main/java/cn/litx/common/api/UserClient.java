package cn.litx.common.api;

import cn.litx.common.dto.UserDTO;
import cn.litx.common.utils.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "auction-user", path = "/user")
public interface UserClient {

    @PostMapping("/register")
    Result<Void> register(@RequestBody UserDTO user);

    @GetMapping("/getByEmail")
    Result<UserDTO> getByEmail(@RequestParam("email") String email);

    @GetMapping("/info/{id}")
    Result<UserDTO> getUserInfo(@PathVariable("id") Long id);

    @PostMapping("/reduceBalance")
    Result<Void> reduceBalance(@RequestParam("userId") Long userId,
                               @RequestParam("amount") BigDecimal amount,
                               @RequestParam(value = "scene", required = false) Integer scene,
                               @RequestParam(value = "refId", required = false) Long refId,
                               @RequestParam(value = "refSn", required = false) String refSn,
                               @RequestParam(value = "remark", required = false) String remark);

    @PostMapping("/addBalance")
    Result<Void> addBalance(@RequestParam("userId") Long userId,
                            @RequestParam("amount") BigDecimal amount,
                            @RequestParam(value = "scene", required = false) Integer scene,
                            @RequestParam(value = "refId", required = false) Long refId,
                            @RequestParam(value = "refSn", required = false) String refSn,
                            @RequestParam(value = "remark", required = false) String remark);

    @PutMapping("/updatePassword")
    Result<Void> updatePassword(@RequestParam("userId") Long userId,
                                @RequestParam("password") String password);

    @PutMapping("/updateEmail")
    Result<Void> updateEmail(@RequestParam("userId") Long userId,
                             @RequestParam("email") String email);

    @PostMapping("/loginRecord")
    Result<Void> recordLogin(@RequestParam("userId") Long userId,
                             @RequestParam(value = "ipAddress", required = false) String ipAddress,
                             @RequestParam(value = "deviceInfo", required = false) String deviceInfo);

    @PostMapping("/operationLog")
    Result<Void> recordOperation(@RequestParam("userId") Long userId,
                                 @RequestParam("username") String username,
                                 @RequestParam("operation") String operation,
                                 @RequestParam(value = "description", required = false) String description,
                                 @RequestParam(value = "targetId", required = false) Long targetId,
                                 @RequestParam(value = "targetType", required = false) String targetType,
                                 @RequestParam(value = "ipAddress", required = false) String ipAddress);
}
