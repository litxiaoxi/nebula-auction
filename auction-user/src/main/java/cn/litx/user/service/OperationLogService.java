package cn.litx.user.service;

import cn.litx.user.domain.OperationLog;
import cn.litx.user.mapper.OperationLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> {

    public void record(Long userId, String username, String operation, String description,
                       Long targetId, String targetType, String ipAddress) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setDescription(description);
        log.setTargetId(targetId);
        log.setTargetType(targetType);
        log.setIpAddress(ipAddress);
        log.setCreateTime(LocalDateTime.now());
        this.save(log);
    }

    public Map<String, Object> list(Long userId, String keyword, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(OperationLog::getUsername, keyword)
                    .or().like(OperationLog::getOperation, keyword)
                    .or().like(OperationLog::getDescription, keyword));
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> p = new Page<>(safePage, safeSize);
        Page<OperationLog> result = this.baseMapper.selectPage(p, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", safePage);
        map.put("pageSize", safeSize);
        return map;
    }
}
