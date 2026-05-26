package cn.litx.user.service;

import cn.litx.user.domain.LoginRecord;
import cn.litx.user.mapper.LoginRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginRecordService extends ServiceImpl<LoginRecordMapper, LoginRecord> {

    public void recordLogin(Long userId, String ipAddress, String deviceInfo) {
        LoginRecord record = new LoginRecord();
        record.setUserId(userId);
        record.setLoginTime(LocalDateTime.now());
        record.setIpAddress(ipAddress);
        record.setDeviceInfo(deviceInfo);
        this.save(record);
    }

    public Map<String, Object> listByUserId(Long userId, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<LoginRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LoginRecord::getUserId, userId)
                .orderByDesc(LoginRecord::getLoginTime);
        Page<LoginRecord> p = new Page<>(safePage, safeSize);
        Page<LoginRecord> result = this.baseMapper.selectPage(p, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", safePage);
        map.put("pageSize", safeSize);
        return map;
    }
}
