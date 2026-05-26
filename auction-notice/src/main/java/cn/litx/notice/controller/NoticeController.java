package cn.litx.notice.controller;

import cn.litx.common.dto.EmailDTO;
import cn.litx.common.utils.Result;
import cn.litx.common.enums.IsRead;
import cn.litx.notice.domain.Notification;
import cn.litx.notice.service.MailService;
import cn.litx.notice.service.NotificationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知服务控制器
 */
@Tag(name = "通知服务", description = "提供邮件发送与站内信管理功能")
@RestController
@RequestMapping("/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final MailService mailService;
    private final NotificationService notificationService;

    /**
     * 发送邮件 (内部调用)
     */
    @Operation(summary = "发送邮件", description = "用于发送验证码、竞拍通知等邮件")
    @PostMapping("/sendEmail")
    public Result<Void> sendEmail(@RequestBody EmailDTO emailDTO) {
        mailService.sendSimpleMail(emailDTO.getTo(), emailDTO.getSubject(), emailDTO.getContent());
        return Result.success();
    }

    /**
     * 获取当前登录用户的通知列表
     */
    @Operation(summary = "获取通知列表", description = "查询当前登录用户的全部站内通知")
    @GetMapping("/list")
    public Result<List<Notification>> list(@RequestHeader("userId") Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .orderByDesc(Notification::getCreateTime);
        return Result.success(notificationService.list(wrapper));
    }

    /**
     * 获取指定用户的通知列表 (内部调用)
     */
    @Operation(summary = "获取指定用户的通知列表 (内部调用)")
    @GetMapping("/list/{userId}")
    public Result<List<Notification>> listInternal(
            @Parameter(description = "用户ID", required = true) @PathVariable("userId") Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .orderByDesc(Notification::getCreateTime);
        return Result.success(notificationService.list(wrapper));
    }

    /**
     * 删除通知
     */
    @Operation(summary = "删除通知", description = "根据ID删除指定的站内通知")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "通知ID", required = true) @PathVariable("id") Long id,
            @RequestHeader("userId") Long userId) {
        Notification notification = notificationService.getById(id);
        if (notification == null) return Result.error("通知不存在");
        if (!notification.getUserId().equals(userId)) return Result.error("无权删除他人通知");
        
        notificationService.removeById(id);
        return Result.success();
    }

    /**
     * 标记为已读
     */
    @Operation(summary = "标记已读", description = "将指定的通知状态更新为已读")
    @PutMapping("/read/{id}")
    public Result<Void> read(
            @Parameter(description = "通知ID", required = true) @PathVariable("id") Long id,
            @RequestHeader("userId") Long userId) {
        Notification notification = notificationService.getById(id);
        if (notification == null) return Result.error("通知不存在");
        if (!notification.getUserId().equals(userId)) return Result.error("无权操作他人通知");

        notification.setIsRead(IsRead.READ);
        notificationService.updateById(notification);
        return Result.success();
    }

    /**
     * 保存站内信通知 (内部调用)
     */
    @Operation(summary = "保存通知", description = "供其他微服务调用，生成一条新的站内通知记录")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Notification notification) {
        notificationService.save(notification);
        return Result.success();
    }
}
