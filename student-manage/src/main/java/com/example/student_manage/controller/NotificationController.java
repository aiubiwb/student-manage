package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.Notification;
import com.example.student_manage.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public List<Notification> list() {
        return notificationService.list();
    }

    @GetMapping("/user/{userId}")
    public List<Notification> getByUserId(@PathVariable Long userId) {
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        return notificationService.list(wrapper);
    }

    @GetMapping("/unread/{userId}")
    public List<Notification> getUnread(@PathVariable Long userId) {
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_read", 0);
        wrapper.orderByDesc("create_time");
        return notificationService.list(wrapper);
    }

    @GetMapping("/unread/count/{userId}")
    public Map<String, Object> getUnreadCount(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_read", 0);
        long count = notificationService.count(wrapper);
        result.put("count", count);
        return result;
    }

    @PutMapping("/read/{id}")
    public Map<String, Object> markAsRead(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Notification notification = notificationService.getById(id);
        if (notification != null) {
            notification.setIsRead(1);
            boolean success = notificationService.updateById(notification);
            result.put("success", success);
        } else {
            result.put("success", false);
            result.put("message", "通知不存在");
        }
        return result;
    }

    @PutMapping("/read/all/{userId}")
    public Map<String, Object> markAllAsRead(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        Notification notification = new Notification();
        notification.setIsRead(1);
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_read", 0);
        boolean success = notificationService.update(notification, wrapper);
        result.put("success", success);
        return result;
    }

    @PostMapping
    public Map<String, Object> save(@RequestBody Notification notification) {
        Map<String, Object> result = new HashMap<>();
        if (notification.getId() == null) {
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
        }
        boolean success = notificationService.saveOrUpdate(notification);
        result.put("success", success);
        result.put("message", success ? "保存成功" : "保存失败");
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = notificationService.removeById(id);
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}
