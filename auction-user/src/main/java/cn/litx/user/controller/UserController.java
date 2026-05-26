package cn.litx.user.controller;

import cn.litx.common.dto.UserDTO;
import cn.litx.common.utils.IPUtil;
import cn.litx.common.utils.PasswordUtil;
import cn.litx.common.utils.Result;
import cn.litx.common.enums.BalanceScene;
import cn.litx.common.enums.UserRole;
import cn.litx.common.enums.UserStatus;
import cn.litx.user.domain.User;
import cn.litx.user.domain.Address;
import cn.litx.user.service.UserService;
import cn.litx.user.service.AddressService;
import cn.litx.user.service.LoginRecordService;
import cn.litx.user.service.OperationLogService;
import cn.litx.user.service.FavoriteService;
import cn.litx.user.service.BrowseHistoryService;
import cn.litx.user.domain.LoginRecord;
import cn.litx.user.domain.OperationLog;
import cn.litx.user.domain.Favorite;
import cn.litx.user.domain.BrowseHistory;
import jakarta.servlet.http.HttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "用户中心", description = "用户基本信息管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // --- 用户功能 ---

    @Operation(summary = "用户注册 (内部调用)")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserDTO userDTO) {
        if (userService.getByEmail(userDTO.getEmail()) != null) {
            return Result.error("该邮箱已被注册");
        }
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        userService.register(user);
        return Result.success();
    }

    @Operation(summary = "根据邮箱查询用户 (内部调用)")
    @GetMapping("/getByEmail")
    public Result<UserDTO> getByEmail(@RequestParam("email") String email) {
        User user = userService.getByEmail(email);
        if (user == null) {
            return Result.success(null);
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        return Result.success(userDTO);
    }
    
    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<UserDTO> getMyInfo(@RequestHeader("userId") Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        userDTO.setPassword(null);
        return Result.success(userDTO);
    }

    @Operation(summary = "根据ID获取用户信息 (内部调用)")
    @GetMapping("/info/{id}")
    public Result<UserDTO> info(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        return Result.success(userDTO);
    }

    @Operation(summary = "修改个人信息")
    @PutMapping("/update")
    public Result<Void> update(@RequestHeader("userId") Long userId, @RequestBody UserDTO userDTO) {
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setId(userId); // 强制设置ID为当前登录用户
        userService.updateInfo(user);
        logOp(userId, "修改个人信息", "修改了个人资料");
        return Result.success();
    }

    @Operation(summary = "修改密码 (内部调用)")
    @PutMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestParam("userId") Long userId,
                                       @RequestParam("password") String password) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(PasswordUtil.encode(password));
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "修改邮箱 (内部调用)")
    @PutMapping("/updateEmail")
    public Result<Void> updateEmail(@RequestParam("userId") Long userId,
                                    @RequestParam("email") String email) {
        User existing = userService.getByEmail(email);
        if (existing != null && !existing.getId().equals(userId)) {
            return Result.error("该邮箱已被其他用户使用");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setEmail(email);
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "用户充值")
    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestHeader("userId") Long userId, @RequestParam("amount") BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("充值金额必须大于0");
        }
        Result<Void> result = userService.recharge(userId, amount);
        if (result.getCode() == 200) {
            logOp(userId, "充值", "充值 ¥" + amount.toPlainString());
        }
        return result;
    }

    @Operation(summary = "用户提现（模拟）")
    @PostMapping("/withdraw")
    public Result<Void> withdraw(@RequestHeader("userId") Long userId, @RequestParam("amount") BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("提现金额必须大于0");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (user.getBalance().compareTo(amount) < 0) {
            return Result.error("余额不足");
        }
        Result<Void> result = userService.reduceBalanceWithFlow(userId, amount, BalanceScene.WITHDRAW, "提现");
        if (result.getCode() == 200) {
            logOp(userId, "提现", "提现 ¥" + amount.toPlainString());
        }
        return result;
    }

    @Operation(summary = "扣减/冻结余额 (内部调用)")
    @PostMapping("/reduceBalance")
    public Result<Void> reduceBalance(@RequestParam("userId") Long userId,
                                      @RequestParam("amount") BigDecimal amount,
                                      @RequestParam(value = "scene", required = false) Integer scene,
                                      @RequestParam(value = "refId", required = false) Long refId,
                                      @RequestParam(value = "refSn", required = false) String refSn,
                                      @RequestParam(value = "remark", required = false) String remark) {
        Integer s = scene == null ? 1 : scene;
        String r = remark;
        if (r == null || r.isBlank()) {
            if (refSn != null && !refSn.isBlank()) {
                r = "支付订单：" + refSn;
            } else if (refId != null) {
                r = "余额扣减，关联ID：" + refId;
            } else {
                r = "系统扣减余额";
            }
        }
        return userService.reduceBalanceWithFlow(userId, amount, BalanceScene.fromCode(s), refId, refSn, r);
    }

    @Operation(summary = "增加余额 (内部调用)")
    @PostMapping("/addBalance")
    public Result<Void> addBalance(@RequestParam("userId") Long userId,
                                   @RequestParam("amount") BigDecimal amount,
                                   @RequestParam(value = "scene", required = false) Integer scene,
                                   @RequestParam(value = "refId", required = false) Long refId,
                                   @RequestParam(value = "refSn", required = false) String refSn,
                                   @RequestParam(value = "remark", required = false) String remark) {
        Integer s = scene == null ? 2 : scene;
        String r = remark;
        if (r == null || r.isBlank()) {
            if (refSn != null && !refSn.isBlank()) {
                r = "余额增加：" + refSn;
            } else if (refId != null) {
                r = "余额增加，关联ID：" + refId;
            } else {
                r = "系统增加余额";
            }
        }
        return userService.addBalanceWithFlow(userId, amount, BalanceScene.fromCode(s), refId, refSn, r);
    }

    @Operation(summary = "查询当前余额")
    @GetMapping("/balance")
    public Result<BigDecimal> getBalance(@RequestHeader("userId") Long userId) {
        User user = userService.getById(userId);
        return user != null ? Result.success(user.getBalance()) : Result.error("用户不存在");
    }

    @Operation(summary = "查询余额 (内部调用)")
    @GetMapping("/balance/{userId}")
    public Result<BigDecimal> getBalanceInternal(@PathVariable("userId") Long userId) {
        User user = userService.getById(userId);
        return user != null ? Result.success(user.getBalance()) : Result.error("用户不存在");
    }

    @Operation(summary = "查询余额流水")
    @GetMapping("/balance/flows")
    public Result<Map<String, Object>> listBalanceFlows(@RequestHeader("userId") Long userId,
                                                         @RequestParam(value = "scene", required = false) Integer scene,
                                                         @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        BalanceScene sceneEnum = scene != null ? BalanceScene.fromCode(scene) : null;
        return Result.success(userService.listBalanceFlows(userId, sceneEnum, page == null ? 1 : page, pageSize == null ? 10 : pageSize));
    }

    // --- 收货地址管理 ---

    private final AddressService addressService;

    private final LoginRecordService loginRecordService;

    private final OperationLogService operationLogService;

    private final FavoriteService favoriteService;

    private final BrowseHistoryService browseHistoryService;

    @Autowired
    private HttpServletRequest request;

    @Operation(summary = "记录登录信息 (内部调用)")
    @PostMapping("/loginRecord")
    public Result<Void> recordLogin(@RequestParam("userId") Long userId,
                                    @RequestParam(value = "ipAddress", required = false) String ipAddress,
                                    @RequestParam(value = "deviceInfo", required = false) String deviceInfo) {
        loginRecordService.recordLogin(userId, ipAddress, deviceInfo);
        return Result.success();
    }

    @Operation(summary = "查询登录记录")
    @GetMapping("/loginRecords")
    public Result<Map<String, Object>> listLoginRecords(@RequestHeader("userId") Long userId,
                                                         @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(loginRecordService.listByUserId(userId, page == null ? 1 : page, pageSize == null ? 10 : pageSize));
    }

    @Operation(summary = "记录操作日志 (内部调用)")
    @PostMapping("/operationLog")
    public Result<Void> recordOperation(@RequestParam("userId") Long userId,
                                        @RequestParam("username") String username,
                                        @RequestParam("operation") String operation,
                                        @RequestParam(value = "description", required = false) String description,
                                        @RequestParam(value = "targetId", required = false) Long targetId,
                                        @RequestParam(value = "targetType", required = false) String targetType,
                                        @RequestParam(value = "ipAddress", required = false) String ipAddress) {
        operationLogService.record(userId, username, operation, description, targetId, targetType, ipAddress);
        return Result.success();
    }

    @Operation(summary = "查询操作日志")
    @GetMapping("/operationLogs")
    public Result<Map<String, Object>> listOperationLogs(
            @RequestHeader("userId") Long myUserId,
            @RequestHeader(value = "role", required = false) String role,
            @RequestParam(value = "all", defaultValue = "false") Boolean all,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long targetUserId = myUserId;
        if ("1".equals(role) && Boolean.TRUE.equals(all)) {
            targetUserId = null;
        }
        return Result.success(operationLogService.list(targetUserId, keyword, page == null ? 1 : page, pageSize == null ? 10 : pageSize));
    }

    // --- 商品收藏 ---

    @Operation(summary = "切换收藏状态")
    @PostMapping("/favorite/toggle")
    public Result<Map<String, Object>> toggleFavorite(@RequestHeader("userId") Long userId,
                                                       @RequestParam("productId") Long productId,
                                                       @RequestParam(value = "productName", required = false) String productName,
                                                       @RequestParam(value = "productImage", required = false) String productImage,
                                                       @RequestParam(value = "productPrice", required = false) java.math.BigDecimal productPrice,
                                                       @RequestParam(value = "productStatus", required = false) Integer productStatus) {
        boolean existed = favoriteService.isFavorited(userId, productId);
        if (existed) {
            favoriteService.remove(userId, productId);
            logOp(userId, "取消收藏", "取消收藏了商品「" + (productName != null ? productName : "#" + productId) + "」", productId, "Product");
            return Result.success(Map.of("favorited", false));
        } else {
            favoriteService.add(userId, productId, productName, productImage, productPrice, productStatus);
            logOp(userId, "收藏商品", "收藏了商品「" + (productName != null ? productName : "#" + productId) + "」", productId, "Product");
            return Result.success(Map.of("favorited", true));
        }
    }

    @Operation(summary = "查询是否已收藏")
    @GetMapping("/favorite/check")
    public Result<Map<String, Object>> checkFavorite(@RequestHeader("userId") Long userId,
                                                      @RequestParam("productId") Long productId) {
        return Result.success(Map.of("favorited", favoriteService.isFavorited(userId, productId)));
    }

    @Operation(summary = "我的收藏列表")
    @GetMapping("/favorite/list")
    public Result<Map<String, Object>> listFavorites(@RequestHeader("userId") Long userId,
                                                      @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(favoriteService.listByUserId(userId, page == null ? 1 : page, pageSize == null ? 10 : pageSize));
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/favorite/{productId}")
    public Result<Void> removeFavorite(@RequestHeader("userId") Long userId,
                                        @PathVariable("productId") Long productId) {
        var fav = favoriteService.getOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
        String name = fav != null ? fav.getProductName() : "#" + productId;
        favoriteService.remove(userId, productId);
        logOp(userId, "取消收藏", "取消收藏了商品「" + name + "」", productId, "Product");
        return Result.success();
    }

    // --- 浏览记录 ---

    @Operation(summary = "记录浏览")
    @PostMapping("/browse/record")
    public Result<Void> recordBrowse(@RequestHeader("userId") Long userId,
                                      @RequestParam("productId") Long productId,
                                      @RequestParam(value = "productName", required = false) String productName,
                                      @RequestParam(value = "productImage", required = false) String productImage,
                                      @RequestParam(value = "productPrice", required = false) java.math.BigDecimal productPrice,
                                      @RequestParam(value = "productStatus", required = false) Integer productStatus) {
        browseHistoryService.record(userId, productId, productName, productImage, productPrice, productStatus);
        return Result.success();
    }

    @Operation(summary = "我的浏览记录")
    @GetMapping("/browse/list")
    public Result<Map<String, Object>> listBrowseHistory(@RequestHeader("userId") Long userId,
                                                          @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(browseHistoryService.listByUserId(userId, page == null ? 1 : page, pageSize == null ? 10 : pageSize));
    }

    @Operation(summary = "删除单条浏览记录")
    @DeleteMapping("/browse/{id}")
    public Result<Void> deleteBrowseHistory(@RequestHeader("userId") Long userId,
                                             @PathVariable("id") Long id) {
        browseHistoryService.removeByIdAndUser(id, userId);
        return Result.success();
    }

    @Operation(summary = "清空浏览记录")
    @DeleteMapping("/browse/clear")
    public Result<Void> clearBrowseHistory(@RequestHeader("userId") Long userId) {
        browseHistoryService.clearByUser(userId);
        return Result.success();
    }

    @Operation(summary = "获取收货地址列表")
    @GetMapping("/address/list")
    public Result<List<Address>> listAddresses(@RequestHeader("userId") Long userId) {
        return Result.success(addressService.listByUserId(userId));
    }

    @Operation(summary = "新增收货地址")
    @PostMapping("/address/add")
    public Result<Void> addAddress(@RequestHeader("userId") Long userId, @RequestBody Address address) {
        address.setUserId(userId);
        if (address.getReceiverName() == null || address.getReceiverName().isBlank()) return Result.error("收货人姓名不能为空");
        if (address.getReceiverPhone() == null || address.getReceiverPhone().isBlank()) return Result.error("收货人手机号不能为空");
        if (address.getReceiverAddress() == null || address.getReceiverAddress().isBlank()) return Result.error("收货地址不能为空");
        addressService.saveOrUpdateAddress(address);
        logOp(userId, "新增收货地址", "新增了收货地址", address.getId(), "Address");
        return Result.success();
    }

    @Operation(summary = "修改收货地址")
    @PutMapping("/address/update")
    public Result<Void> updateAddress(@RequestHeader("userId") Long userId, @RequestBody Address address) {
        Address db = addressService.getById(address.getId());
        if (db == null || !db.getUserId().equals(userId)) return Result.error("地址不存在");
        address.setUserId(userId);
        addressService.saveOrUpdateAddress(address);
        logOp(userId, "修改收货地址", "修改了收货地址", address.getId(), "Address");
        return Result.success();
    }

    @Operation(summary = "删除收货地址")
    @DeleteMapping("/address/{id}")
    public Result<Void> deleteAddress(@RequestHeader("userId") Long userId, @PathVariable("id") Long id) {
        addressService.deleteById(id, userId);
        logOp(userId, "删除收货地址", "删除了收货地址", id, "Address");
        return Result.success();
    }

    @Operation(summary = "设置默认地址")
    @PutMapping("/address/default/{id}")
    public Result<Void> setDefaultAddress(@RequestHeader("userId") Long userId, @PathVariable("id") Long id) {
        addressService.setDefault(id, userId);
        logOp(userId, "设置默认地址", "设置了默认地址", id, "Address");
        return Result.success();
    }

    // --- 管理员功能 ---

    @Operation(summary = "用户列表 (管理员)")
    @GetMapping("/admin/list")
    public Result<List<UserDTO>> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "role", required = false) Integer role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词模糊搜索（昵称或邮箱）
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getNickname, keyword).or().like(User::getEmail, keyword));
        }
        
        // 状态过滤
        if (status != null) {
            wrapper.eq(User::getStatus, UserStatus.fromCode(status));
        }
        
        // 角色过滤
        if (role != null) {
            wrapper.eq(User::getRole, UserRole.fromCode(role));
        }
        
        List<User> list = userService.list(wrapper);
        List<UserDTO> dtoList = list.stream().map(user -> {
            UserDTO dto = new UserDTO();
            BeanUtils.copyProperties(user, dto);
            dto.setPassword(null);
            return dto;
        }).collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @Operation(summary = "添加用户 (管理员)")
    @PostMapping("/admin/add")
    public Result<Void> addUser(@RequestBody UserDTO userDTO) {
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        userService.save(user);
        logOpFromRequest("添加用户", "管理员添加了用户 " + (user.getNickname() != null ? user.getNickname() : user.getEmail()), user.getId(), "User");
        return Result.success();
    }

    @Operation(summary = "修改用户 (管理员)")
    @PutMapping("/admin/update")
    public Result<Void> adminUpdateUser(@RequestBody UserDTO userDTO) {
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userService.updateById(user);
        logOpFromRequest("修改用户", "管理员修改了用户信息", user.getId(), "User");
        return Result.success();
    }

    @Operation(summary = "删除用户 (管理员)")
    @DeleteMapping("/admin/delete/{id}")
    public Result<Void> deleteUser(@PathVariable("id") Long id) {
        userService.removeById(id);
        logOpFromRequest("删除用户", "管理员删除了用户", id, "User");
        return Result.success();
    }

    @Operation(summary = "锁定/解锁用户 (管理员)")
    @PutMapping("/admin/toggleStatus")
    public Result<Void> toggleUserStatus(
            @RequestParam("userId") Long userId,
            @RequestParam("currentUserId") Long currentUserId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (userId.equals(currentUserId)) {
            return Result.error("不允许锁定自己的账户");
        }

        boolean isLocking = user.getStatus() == UserStatus.NORMAL;
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, userId)
                .set(User::getStatus, isLocking ? UserStatus.LOCKED : UserStatus.NORMAL)
                .set(User::getLockTime, isLocking ? java.time.LocalDateTime.now() : null);
        userService.update(wrapper);
        logOp(currentUserId, isLocking ? "锁定用户" : "解锁用户", (isLocking ? "锁定了用户 " : "解锁了用户 ") + (user.getNickname() != null ? user.getNickname() : user.getEmail()), userId, "User");
        return Result.success();
    }

    @Operation(summary = "设置/取消管理员 (管理员)")
    @PutMapping("/admin/toggleAdmin")
    public Result<Void> toggleAdminRole(
            @RequestParam("userId") Long userId,
            @RequestParam("currentUserId") Long currentUserId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 如果当前用户和目标用户是同一个人，且目标用户当前是管理员，则不允许取消管理员权限
        if (userId.equals(currentUserId) && user.getRole() == UserRole.ADMIN) {
            return Result.error("不允许取消自己的管理员权限");
        }
        
        user.setRole(user.getRole() == UserRole.USER ? UserRole.ADMIN : UserRole.USER);
        userService.updateById(user);
        boolean isAdmin = user.getRole() == UserRole.ADMIN;
        logOp(currentUserId, isAdmin ? "设置管理员" : "取消管理员",
                (isAdmin ? "将用户 " : "取消了用户 ") + (user.getNickname() != null ? user.getNickname() : user.getEmail()) + (isAdmin ? " 设为管理员" : " 的管理员权限"),
                userId, "User");
        return Result.success();
    }

    private void logOp(Long userId, String operation, String description) {
        logOp(userId, operation, description, null, null);
    }

    private void logOp(Long userId, String operation, String description, Long targetId, String targetType) {
        try {
            User u = userService.getById(userId);
            String nickname = u != null ? u.getNickname() : "用户#" + userId;
            operationLogService.record(userId, nickname, operation, description, targetId, targetType, IPUtil.getClientIP(request));
        } catch (Exception ignored) {
        }
    }

    private void logOpFromRequest(String operation, String description, Long targetId, String targetType) {
        try {
            String operatorIdStr = request.getHeader("userId");
            if (operatorIdStr != null && !operatorIdStr.isBlank()) {
                logOp(Long.valueOf(operatorIdStr), operation, description, targetId, targetType);
            }
        } catch (Exception ignored) {
        }
    }
}
