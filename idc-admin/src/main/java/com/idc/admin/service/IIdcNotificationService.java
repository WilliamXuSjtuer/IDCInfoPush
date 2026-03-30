package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcNotification;

import java.util.List;

public interface IIdcNotificationService extends IService<IdcNotification> {
    List<IdcNotification> getNotificationsByUserId(Long userId);
    IdcNotification getNotificationById(Long id);
    void createNotification(IdcNotification notification);
    void markAsRead(Long id);
    void deleteNotification(Long id);
    long getUnreadCount(Long userId);
    void sendNotificationToUser(Long userId, String title, String content);
}
