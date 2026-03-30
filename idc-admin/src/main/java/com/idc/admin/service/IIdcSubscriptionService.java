package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcSubscription;

import java.util.List;

public interface IIdcSubscriptionService extends IService<IdcSubscription> {
    List<IdcSubscription> getSubscriptionsByUserId(Long userId);
    List<Long> getSubscribedIdcIds(Long userId);
    boolean isSubscribed(Long userId, Long idcId);
    void subscribe(Long userId, Long idcId, Integer notificationType);
    void unsubscribe(Long userId, Long idcId);
    List<Long> getUserIdsSubscribedToIdc(Long idcId);
}
