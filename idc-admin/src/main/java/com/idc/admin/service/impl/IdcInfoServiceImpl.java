package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.IdcInfoTag;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.mapper.IdcInfoTagMapper;
import com.idc.admin.service.IIdcInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IdcInfoServiceImpl extends ServiceImpl<IdcInfoMapper, IdcInfo> implements IIdcInfoService {

    @Autowired
    private IdcInfoTagMapper idcInfoTagMapper;

    @Override
    public Page<IdcInfo> selectPage(Page<IdcInfo> page, String keyword, String province, String city, List<Long> tagIds) {
        LambdaQueryWrapper<IdcInfo> wrapper = new LambdaQueryWrapper<>();
        buildKeywordCondition(wrapper, keyword);
        if (StringUtils.hasText(province)) {
            wrapper.eq(IdcInfo::getProvince, province);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(IdcInfo::getCity, city);
        }
        if (tagIds != null && !tagIds.isEmpty()) {
            List<Long> idcIds = idcInfoTagMapper.selectList(
                new LambdaQueryWrapper<IdcInfoTag>()
                    .in(IdcInfoTag::getTagId, tagIds)
            ).stream().map(IdcInfoTag::getIdcId).distinct().collect(Collectors.toList());
            if (!idcIds.isEmpty()) {
                wrapper.in(IdcInfo::getId, idcIds);
            } else {
                wrapper.eq(IdcInfo::getId, -1L);
            }
        }
        wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        return page(page, wrapper);
    }

    @Override
    public List<IdcInfo> searchByKeyword(String keyword) {
        LambdaQueryWrapper<IdcInfo> wrapper = new LambdaQueryWrapper<>();
        buildKeywordCondition(wrapper, keyword);
        wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        return list(wrapper);
    }

    @Override
    public void updateReliabilityScore(Long idcId, Integer score) {
        IdcInfo idcInfo = getById(idcId);
        if (idcInfo != null) {
            idcInfo.setReliabilityScore(score);
            updateById(idcInfo);
        }
    }

    private void buildKeywordCondition(LambdaQueryWrapper<IdcInfo> wrapper, String keyword) {
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(IdcInfo::getName, keyword)
                .or().like(IdcInfo::getAddress, keyword)
                .or().like(IdcInfo::getContactName, keyword)
                .or().like(IdcInfo::getDescription, keyword)
            );
        }
    }
}
