package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.IdcTag;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.mapper.IdcTagMapper;
import com.idc.admin.service.IAutoTagService;
import com.idc.admin.service.IIdcInfoTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AutoTagServiceImpl implements IAutoTagService {

    private static final Map<String, String> KEYWORD_TAG_MAP = new HashMap<>();
    
    static {
        KEYWORD_TAG_MAP.put("北京", "华北地区");
        KEYWORD_TAG_MAP.put("天津", "华北地区");
        KEYWORD_TAG_MAP.put("河北", "华北地区");
        KEYWORD_TAG_MAP.put("上海", "华东地区");
        KEYWORD_TAG_MAP.put("江苏", "华东地区");
        KEYWORD_TAG_MAP.put("浙江", "华东地区");
        KEYWORD_TAG_MAP.put("广东", "华南地区");
        KEYWORD_TAG_MAP.put("深圳", "华南地区");
        KEYWORD_TAG_MAP.put("广州", "华南地区");
        KEYWORD_TAG_MAP.put("成都", "西南地区");
        KEYWORD_TAG_MAP.put("重庆", "西南地区");
        KEYWORD_TAG_MAP.put("西安", "西北地区");
        KEYWORD_TAG_MAP.put("金融", "金融行业");
        KEYWORD_TAG_MAP.put("银行", "金融行业");
        KEYWORD_TAG_MAP.put("证券", "金融行业");
        KEYWORD_TAG_MAP.put("电商", "电商行业");
        KEYWORD_TAG_MAP.put("互联网", "互联网行业");
        KEYWORD_TAG_MAP.put("游戏", "游戏行业");
        KEYWORD_TAG_MAP.put("视频", "视频行业");
        KEYWORD_TAG_MAP.put("政务", "政务行业");
        KEYWORD_TAG_MAP.put("医疗", "医疗行业");
        KEYWORD_TAG_MAP.put("教育", "教育行业");
        KEYWORD_TAG_MAP.put("电信", "运营商");
        KEYWORD_TAG_MAP.put("联通", "运营商");
        KEYWORD_TAG_MAP.put("移动", "运营商");
        KEYWORD_TAG_MAP.put("T3", "T3级");
        KEYWORD_TAG_MAP.put("T4", "T4级");
        KEYWORD_TAG_MAP.put("国标", "国标机房");
        KEYWORD_TAG_MAP.put("双路", "双路供电");
        KEYWORD_TAG_MAP.put("三路", "三路供电");
    }

    @Autowired
    private IdcInfoMapper idcInfoMapper;

    @Autowired
    private IdcTagMapper tagMapper;

    @Autowired
    private IIdcInfoTagService idcInfoTagService;

    @Override
    public List<String> recommendTags(IdcInfo idcInfo) {
        Set<String> recommendedTags = new HashSet<>();
        String content = buildContent(idcInfo);
        for (Map.Entry<String, String> entry : KEYWORD_TAG_MAP.entrySet()) {
            if (content.contains(entry.getKey())) {
                recommendedTags.add(entry.getValue());
            }
        }
        if (idcInfo.getProvince() != null && !idcInfo.getProvince().isEmpty()) {
            recommendedTags.add(idcInfo.getProvince());
        }
        if (idcInfo.getCity() != null && !idcInfo.getCity().isEmpty()) {
            recommendedTags.add(idcInfo.getCity());
        }
        return new ArrayList<>(recommendedTags);
    }

    @Override
    public void autoTagIdc(Long idcId) {
        IdcInfo idcInfo = idcInfoMapper.selectById(idcId);
        if (idcInfo == null) {
            return;
        }
        List<String> recommendedTags = recommendTags(idcInfo);
        List<Long> tagIds = new ArrayList<>();
        for (String tagName : recommendedTags) {
            IdcTag tag = tagMapper.selectOne(new LambdaQueryWrapper<IdcTag>()
                    .eq(IdcTag::getTagName, tagName)
                    .eq(IdcTag::getDeleted, 0));
            if (tag == null) {
                tag = new IdcTag();
                tag.setTagName(tagName);
                tag.setTagColor(generateRandomColor());
                tag.setSort(0);
                tag.setDeleted(0);
                tagMapper.insert(tag);
            }
            tagIds.add(tag.getId());
        }
        List<Long> existingTagIds = idcInfoTagService.getTagIdsByIdcId(idcId);
        idcInfoTagService.unbindTags(idcId, existingTagIds);
        idcInfoTagService.bindTags(idcId, tagIds);
    }

    @Override
    public void autoTagAll() {
        List<IdcInfo> idcInfoList = idcInfoMapper.selectList(new LambdaQueryWrapper<IdcInfo>()
                .eq(IdcInfo::getDeleted, 0));
        for (IdcInfo idcInfo : idcInfoList) {
            autoTagIdc(idcInfo.getId());
        }
    }

    private String buildContent(IdcInfo idcInfo) {
        StringBuilder sb = new StringBuilder();
        if (idcInfo.getName() != null) sb.append(idcInfo.getName()).append(" ");
        if (idcInfo.getAddress() != null) sb.append(idcInfo.getAddress()).append(" ");
        if (idcInfo.getProvince() != null) sb.append(idcInfo.getProvince()).append(" ");
        if (idcInfo.getCity() != null) sb.append(idcInfo.getCity()).append(" ");
        if (idcInfo.getDescription() != null) sb.append(idcInfo.getDescription()).append(" ");
        if (idcInfo.getContactName() != null) sb.append(idcInfo.getContactName()).append(" ");
        return sb.toString();
    }

    private String generateRandomColor() {
        String[] colors = {"#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399"};
        return colors[new Random().nextInt(colors.length)];
    }
}
