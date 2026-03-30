package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcUserFavorite;
import com.idc.admin.mapper.IdcUserFavoriteMapper;
import com.idc.admin.service.IIdcUserFavoriteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IdcUserFavoriteServiceImpl extends ServiceImpl<IdcUserFavoriteMapper, IdcUserFavorite> implements IIdcUserFavoriteService {

    @Override
    public boolean isFavorited(Long userId, Long idcId, Integer type) {
        return count(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getUserId, userId)
                .eq(IdcUserFavorite::getIdcId, idcId)
                .eq(IdcUserFavorite::getType, type)) > 0;
    }

    @Override
    public void addFavorite(Long userId, Long idcId, Integer type) {
        if (!isFavorited(userId, idcId, type)) {
            IdcUserFavorite favorite = new IdcUserFavorite();
            favorite.setUserId(userId);
            favorite.setIdcId(idcId);
            favorite.setType(type);
            save(favorite);
        }
    }

    @Override
    public void removeFavorite(Long userId, Long idcId, Integer type) {
        remove(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getUserId, userId)
                .eq(IdcUserFavorite::getIdcId, idcId)
                .eq(IdcUserFavorite::getType, type));
    }

    @Override
    public List<Long> getFavoriteIdcIds(Long userId, Integer type) {
        List<IdcUserFavorite> favorites = list(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getUserId, userId)
                .eq(IdcUserFavorite::getType, type)
                .orderByDesc(IdcUserFavorite::getCreateTime));
        return favorites.stream()
                .map(IdcUserFavorite::getIdcId)
                .collect(Collectors.toList());
    }

    @Override
    public long getFavoriteCount(Long idcId, Integer type) {
        return count(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getIdcId, idcId)
                .eq(IdcUserFavorite::getType, type));
    }
}
