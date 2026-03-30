package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcUserFavorite;

import java.util.List;

public interface IIdcUserFavoriteService extends IService<IdcUserFavorite> {
    boolean isFavorited(Long userId, Long idcId, Integer type);
    void addFavorite(Long userId, Long idcId, Integer type);
    void removeFavorite(Long userId, Long idcId, Integer type);
    List<Long> getFavoriteIdcIds(Long userId, Integer type);
    long getFavoriteCount(Long idcId, Integer type);
}
