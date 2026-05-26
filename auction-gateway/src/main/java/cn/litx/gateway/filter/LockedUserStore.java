package cn.litx.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class LockedUserStore {

    private final Map<Long, Long> lockedUsers = new ConcurrentHashMap<>();

    public void addLockedUser(Long userId, Long lockTimestamp) {
        lockedUsers.put(userId, lockTimestamp);
        log.info("缓存锁定用户: userId={}, lockTime={}", userId, lockTimestamp);
    }

    public void removeLockedUser(Long userId) {
        lockedUsers.remove(userId);
        log.info("移除锁定缓存: userId={}", userId);
    }

    public Long getLockTimestamp(Long userId) {
        return lockedUsers.get(userId);
    }

    @Scheduled(fixedRate = 600_000)
    public void cleanExpiredEntries() {
        long now = System.currentTimeMillis();
        long twentyFourHours = 24 * 60 * 60 * 1000L;
        lockedUsers.entrySet().removeIf(entry -> {
            boolean expired = now - entry.getValue() > twentyFourHours;
            if (expired) {
                log.debug("清理过期锁定缓存: userId={}", entry.getKey());
            }
            return expired;
        });
    }
}
