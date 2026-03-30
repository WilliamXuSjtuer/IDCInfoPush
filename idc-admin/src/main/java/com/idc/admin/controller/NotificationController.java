package com.idc.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.IdcNotification;
import com.idc.admin.entity.IdcSubscription;
import com.idc.admin.entity.IdcUserNotificationConfig;
import com.idc.admin.service.IIdcNotificationService;
import com.idc.admin.service.IIdcSubscriptionService;
import com.idc.admin.service.IIdcUserNotificationConfigService;
import com.idc.common.core.domain.R;
import com.idc.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/idc/notification")
public class NotificationController {

    @Autowired
    private IIdcNotificationService notificationService;

    @Autowired
    private IIdcUserNotificationConfigService configService;

    @Autowired
    private IIdcSubscriptionService subscriptionService;

    @GetMapping("/list")
    public R<List<IdcNotification>> list() {
        Long userId = SecurityUtils.getUserId();
        List<IdcNotification> notifications = notificationService.getNotificationsByUserId(userId);
        return R.ok(notifications);
    }

    @GetMapping("/unread-count")
    public R<Map<String, Object>> getUnreadCount() {
        Long userId = SecurityUtils.getUserId();
        long count = notificationService.getUnreadCount(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return R.ok(result);
    }

    @PutMapping("/read/{id}")
    public R<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return R.ok();
    }

    @PutMapping("/read-all")
    public R<Void> markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        List<IdcNotification> notifications = notificationService.getNotificationsByUserId(userId);
        for (IdcNotification notification : notifications) {
            if (notification.getIsRead() == 0) {
                notificationService.markAsRead(notification.getId());
            }
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return R.ok();
    }

    @DeleteMapping("/batch")
    public R<Void> batchDelete(@RequestBody Long[] ids) {
        for (Long id : ids) {
            notificationService.deleteNotification(id);
        }
        return R.ok();
    }

    @GetMapping("/config")
    public R<List<IdcUserNotificationConfig>> getConfig() {
        Long userId = SecurityUtils.getUserId();
        List<IdcUserNotificationConfig> configs = configService.getConfigsByUserId(userId);
        return R.ok(configs);
    }

    @PostMapping("/config")
    public R<Void> updateConfig(@RequestBody IdcUserNotificationConfig config) {
        Long userId = SecurityUtils.getUserId();
        configService.saveOrUpdateConfig(userId, config.getNotificationType(), 
                config.getConfigValue(), config.getEnabled());
        return R.ok();
    }

    @DeleteMapping("/config/{id}")
    public R<Void> deleteConfig(@PathVariable Long id) {
        configService.deleteConfig(id);
        return R.ok();
    }

    @GetMapping("/subscription/list")
    public R<List<IdcSubscription>> getSubscriptions() {
        Long userId = SecurityUtils.getUserId();
        List<IdcSubscription> subscriptions = subscriptionService.getSubscriptionsByUserId(userId);
        return R.ok(subscriptions);
    }

    @GetMapping("/subscription/check/{idcId}")
    public R<Map<String, Object>> checkSubscription(@PathVariable Long idcId) {
        Long userId = SecurityUtils.getUserId();
        boolean subscribed = subscriptionService.isSubscribed(userId, idcId);
        Map<String, Object> result = new HashMap<>();
        result.put("subscribed", subscribed);
        return R.ok(result);
    }

    @PostMapping("/subscribe/{idcId}")
    public R<Void> subscribe(@PathVariable Long idcId, @RequestBody(required = false) Map<String, Integer> params) {
        Long userId = SecurityUtils.getUserId();
        Integer notificationType = params != null ? params.getOrDefault("notificationType", 1) : 1;
        subscriptionService.subscribe(userId, idcId, notificationType);
        return R.ok();
    }

    @DeleteMapping("/subscribe/{idcId}")
    public R<Void> unsubscribe(@PathVariable Long idcId) {
        Long userId = SecurityUtils.getUserId();
        subscriptionService.unsubscribe(userId, idcId);
        return R.ok();
    }
}
