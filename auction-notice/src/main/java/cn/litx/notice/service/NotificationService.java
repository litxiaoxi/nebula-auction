package cn.litx.notice.service;

import cn.litx.notice.domain.Notification;
import cn.litx.notice.mapper.NotificationMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 通知记录服务实现类
 */
@Service
public class NotificationService extends ServiceImpl<NotificationMapper, Notification> {
}
