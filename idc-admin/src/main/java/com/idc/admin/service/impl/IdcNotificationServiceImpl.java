package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcNotification;
import com.idc.admin.mapper.IdcNotificationMapper;
import com.idc.admin.service.IIdcNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IdcNotificationServiceImpl extends ServiceImpl<IdcNotificationMapper, IdcNotification> implements IIdcNotificationService {

    @Autowired
    private IdcNotificationMapper notificationMapper;

    @Override
    public List<IdcNotification> getNotificationsByUserId(Long userId) {
        return notificationMapper.selectList(new LambdaQueryWrapper<IdcNotification>()
                .eq(IdcNotification::getUserId, userId)
                .eq(IdcNotification::getDeleted, 0)
                .orderByDesc(IdcNotification::getCreateTime));
    }

    @Override
    public IdcNotification getNotificationById(Long id) {
        return notificationMapper.selectById(id);
    }

    @Override
    public void createNotification(IdcNotification notification) {
        notificationMapper.insert(notification);
    }

    @Override
    public void markAsRead(Long id) {
        IdcNotification notification = new IdcNotification();
        notification.setId(id);
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
    }

    @Override
    public void deleteNotification(Long id) {
        IdcNotification notification = new IdcNotification();
        notification.setId(id);
        notification.setDeleted(1);
        notificationMapper.updateById(notification);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<IdcNotification>()
                .eq(IdcNotification::getUserId, userId)
                .eq(IdcNotification::getIsRead, 0)
                .eq(IdcNotification::getDeleted, 0));
    }

    @Override
    public void sendNotificationToUser(Long userId, String title, String content) {
        IdcNotification notification = new IdcNotification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(1);
        notification.setIsRead(0);
        notification.setDeleted(0);
        notificationMapper.insert(notification);
    }
}
