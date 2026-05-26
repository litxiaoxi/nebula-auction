package cn.litx.user.service;

import cn.litx.common.enums.BalanceScene;
import cn.litx.common.enums.UserRole;
import cn.litx.common.enums.UserStatus;
import cn.litx.user.domain.User;
import cn.litx.common.utils.Result;
import cn.litx.user.domain.BalanceFlow;
import cn.litx.user.mapper.BalanceFlowMapper;
import cn.litx.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private BalanceFlowMapper balanceFlowMapper;

    public User getByEmail(String email) {
        return this.getOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
    }

    public void register(User user) {
        // 设置默认值
        user.setPassword(cn.litx.common.utils.PasswordUtil.encode(user.getPassword()));
        user.setBalance(BigDecimal.ZERO);
        user.setRole(UserRole.USER);
        user.setStatus(UserStatus.NORMAL);
        this.save(user);
    }

    /**
     * 充值逻辑
     */
    public Result<Void> recharge(Long userId, BigDecimal amount) {
        return addBalanceWithFlow(userId, amount, BalanceScene.RECHARGE, null, null, "充值");
    }

    /**
     * 更新用户信息 (过滤敏感字段)
     */
    public void updateInfo(User user) {
        // 不允许通过此接口修改余额、角色、邮箱等
        user.setBalance(null);
        user.setRole(null);
        user.setEmail(null);
        user.setPassword(null);
        this.updateById(user);
    }

    @Transactional
    public Result<Void> reduceBalanceWithFlow(Long userId, BigDecimal amount, BalanceScene scene, Long refId, String refSn, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("金额必须大于0");
        }
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (user.getBalance().compareTo(amount) < 0) {
            return Result.error("余额不足");
        }

        BigDecimal before = user.getBalance();
        BigDecimal after = before.subtract(amount);
        user.setBalance(after);
        this.updateById(user);

        BalanceFlow flow = new BalanceFlow();
        flow.setUserId(userId);
        flow.setChangeAmount(amount.negate());
        flow.setBalanceBefore(before);
        flow.setBalanceAfter(after);
        flow.setScene(scene);
        flow.setRefId(refId);
        flow.setRefSn(refSn);
        flow.setRemark(remark);
        balanceFlowMapper.insert(flow);
        return Result.success();
    }

    @Transactional
    public Result<Void> addBalanceWithFlow(Long userId, BigDecimal amount, BalanceScene scene, Long refId, String refSn, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("金额必须大于0");
        }
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        BigDecimal before = user.getBalance();
        BigDecimal after = before.add(amount);
        user.setBalance(after);
        this.updateById(user);

        BalanceFlow flow = new BalanceFlow();
        flow.setUserId(userId);
        flow.setChangeAmount(amount);
        flow.setBalanceBefore(before);
        flow.setBalanceAfter(after);
        flow.setScene(scene);
        flow.setRefId(refId);
        flow.setRefSn(refSn);
        flow.setRemark(remark);
        balanceFlowMapper.insert(flow);
        return Result.success();
    }

    public Result<Void> reduceBalanceWithFlow(Long userId, BigDecimal amount, BalanceScene scene, String remark) {
        return reduceBalanceWithFlow(userId, amount, scene, null, null, remark);
    }

    public Result<Void> addBalanceWithFlow(Long userId, BigDecimal amount, BalanceScene scene, String remark) {
        return addBalanceWithFlow(userId, amount, scene, null, null, remark);
    }

    public Map<String, Object> listBalanceFlows(Long userId, BalanceScene scene, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<BalanceFlow> wrapper = new LambdaQueryWrapper<BalanceFlow>()
                .eq(BalanceFlow::getUserId, userId)
                .orderByDesc(BalanceFlow::getCreateTime);
        if (scene != null) {
            wrapper.eq(BalanceFlow::getScene, scene);
        }
        Page<BalanceFlow> p = new Page<>(safePage, safeSize);
        Page<BalanceFlow> result = balanceFlowMapper.selectPage(p, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", result.getCurrent());
        map.put("pageSize", result.getSize());
        return map;
    }
}
