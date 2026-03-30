package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcSubscription;
import com.idc.admin.mapper.IdcSubscriptionMapper;
import com.idc.admin.service.IIdcSubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IdcSubscriptionServiceImpl extends ServiceImpl<IdcSubscriptionMapper, IdcSubscription> implements IIdcSubscriptionService {

    @Autowired
    private IdcSubscriptionMapper subscriptionMapper;

    @Override
    public List<IdcSubscription> getSubscriptionsByUserId(Long userId) {
        return subscriptionMapper.selectList(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getUserId, userId)
                .eq(IdcSubscription::getDeleted, 0)
                .orderByDesc(IdcSubscription::getCreateTime));
    }

    @Override
    public List<Long> getSubscribedIdcIds(Long userId) {
        List<IdcSubscription> subscriptions = subscriptionMapper.selectList(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getUserId, userId)
                .eq(IdcSubscription::getEnabled, 1)
                .eq(IdcSubscription::getDeleted, 0));
        return subscriptions.stream()
                .map(IdcSubscription::getIdcId)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isSubscribed(Long userId, Long idcId) {
        return subscriptionMapper.selectCount(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getUserId, userId)
                .eq(IdcSubscription::getIdcId, idcId)
                .eq(IdcSubscription::getEnabled, 1)
                .eq(IdcSubscription::getDeleted, 0)) > 0;
    }

    @Override
    public void subscribe(Long userId, Long idcId, Integer notificationType) {
        IdcSubscription existing = subscriptionMapper.selectOne(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getUserId, userId)
                .eq(IdcSubscription::getIdcId, idcId)
                .eq(IdcSubscription::getDeleted, 0));
        
        if (existing != null) {
            existing.setEnabled(1);
            existing.setNotificationType(notificationType);
            subscriptionMapper.updateById(existing);
        } else {
            IdcSubscription subscription = new IdcSubscription();
            subscription.setUserId(userId);
            subscription.setIdcId(idcId);
            subscription.setNotificationType(notificationType);
            subscription.setEnabled(1);
            subscription.setDeleted(0);
            subscriptionMapper.insert(subscription);
        }
    }

    @Override
    public void unsubscribe(Long userId, Long idcId) {
        IdcSubscription subscription = subscriptionMapper.selectOne(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getUserId, userId)
                .eq(IdcSubscription::getIdcId, idcId)
                .eq(IdcSubscription::getDeleted, 0));
        
        if (subscription != null) {
            subscription.setEnabled(0);
            subscriptionMapper.updateById(subscription);
        }
    }

    @Override
    public List<Long> getUserIdsSubscribedToIdc(Long idcId) {
        List<IdcSubscription> subscriptions = subscriptionMapper.selectList(new LambdaQueryWrapper<IdcSubscription>()
                .eq(IdcSubscription::getIdcId, idcId)
                .eq(IdcSubscription::getEnabled, 1)
                .eq(IdcSubscription::getDeleted, 0));
        return subscriptions.stream()
                .map(IdcSubscription::getUserId)
                .collect(Collectors.toList());
    }
}
