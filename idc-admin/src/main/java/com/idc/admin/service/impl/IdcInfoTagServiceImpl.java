package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcInfoTag;
import com.idc.admin.mapper.IdcInfoTagMapper;
import com.idc.admin.service.IIdcInfoTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IdcInfoTagServiceImpl extends ServiceImpl<IdcInfoTagMapper, IdcInfoTag> implements IIdcInfoTagService {

    @Override
    @Transactional
    public void bindTags(Long idcId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        List<IdcInfoTag> infoTags = tagIds.stream()
                .map(tagId -> {
                    IdcInfoTag infoTag = new IdcInfoTag();
                    infoTag.setIdcId(idcId);
                    infoTag.setTagId(tagId);
                    return infoTag;
                })
                .collect(Collectors.toList());
        saveBatch(infoTags);
    }

    @Override
    @Transactional
    public void unbindTags(Long idcId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        remove(new LambdaQueryWrapper<IdcInfoTag>()
                .eq(IdcInfoTag::getIdcId, idcId)
                .in(IdcInfoTag::getTagId, tagIds));
    }

    @Override
    public List<Long> getTagIdsByIdcId(Long idcId) {
        List<IdcInfoTag> infoTags = list(new LambdaQueryWrapper<IdcInfoTag>()
                .eq(IdcInfoTag::getIdcId, idcId));
        return infoTags.stream()
                .map(IdcInfoTag::getTagId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getIdcIdsByTagId(Long tagId) {
        List<IdcInfoTag> infoTags = list(new LambdaQueryWrapper<IdcInfoTag>()
                .eq(IdcInfoTag::getTagId, tagId));
        return infoTags.stream()
                .map(IdcInfoTag::getIdcId)
                .collect(Collectors.toList());
    }
}
