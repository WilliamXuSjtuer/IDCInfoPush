package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idc.admin.dto.MultiSourceResult;
import com.idc.admin.dto.SearchRequest;
import com.idc.admin.dto.SearchResult;
import com.idc.admin.entity.IdcAttachment;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.IdcInfoTag;
import com.idc.admin.entity.IdcSearchHistory;
import com.idc.admin.mapper.IdcAttachmentMapper;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.mapper.IdcInfoTagMapper;
import com.idc.admin.mapper.IdcSearchHistoryMapper;
import com.idc.admin.service.ISearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements ISearchService {

    @Autowired
    private IdcInfoMapper idcInfoMapper;

    @Autowired
    private IdcSearchHistoryMapper searchHistoryMapper;

    @Autowired
    private IdcInfoTagMapper idcInfoTagMapper;

    @Autowired
    private IdcAttachmentMapper attachmentMapper;

    @Override
    public SearchResult search(SearchRequest request, Long userId) {
        long startTime = System.currentTimeMillis();

        SearchResult result = new SearchResult();

        Page<IdcInfo> page = advancedSearch(request);

        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(request.getPageNum());
        result.setPageSize(request.getPageSize());

        if (StringUtils.hasText(request.getKeyword())) {
            result.setSuggestions(getSuggestions(request.getKeyword(), 5));
            recordSearch(request.getKeyword(), userId);
        }

        result.setHotKeywords(getHotKeywords(10));

        result.setSearchTime(System.currentTimeMillis() - startTime);

        return result;
    }

    @Override
    public Page<IdcInfo> advancedSearch(SearchRequest request) {
        Page<IdcInfo> page = new Page<>(request.getPageNum(), request.getPageSize());

        LambdaQueryWrapper<IdcInfo> wrapper = new LambdaQueryWrapper<>();

        buildKeywordCondition(wrapper, request.getKeyword());

        if (StringUtils.hasText(request.getProvince())) {
            wrapper.eq(IdcInfo::getProvince, request.getProvince());
        }
        if (StringUtils.hasText(request.getCity())) {
            wrapper.eq(IdcInfo::getCity, request.getCity());
        }
        if (request.getMinScore() != null) {
            wrapper.ge(IdcInfo::getReliabilityScore, request.getMinScore());
        }
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<Long> idcIds = idcInfoTagMapper.selectList(
                new LambdaQueryWrapper<IdcInfoTag>()
                    .in(IdcInfoTag::getTagId, request.getTagIds())
            ).stream().map(IdcInfoTag::getIdcId).distinct().collect(Collectors.toList());

            if (!idcIds.isEmpty()) {
                wrapper.in(IdcInfo::getId, idcIds);
            } else {
                wrapper.eq(IdcInfo::getId, -1L);
            }
        }

        String sortField = StringUtils.hasText(request.getSortField()) ? request.getSortField() : "reliabilityScore";
        boolean isAsc = "asc".equalsIgnoreCase(request.getSortOrder());

        switch (sortField) {
            case "reliabilityScore":
                wrapper.orderBy(true, !isAsc, IdcInfo::getReliabilityScore);
                break;
            case "createTime":
                wrapper.orderBy(true, !isAsc, IdcInfo::getCreateTime);
                break;
            case "name":
                wrapper.orderBy(true, isAsc, IdcInfo::getName);
                break;
            default:
                wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        }

        return idcInfoMapper.selectPage(page, wrapper);
    }

    private void buildKeywordCondition(LambdaQueryWrapper<IdcInfo> wrapper, String keyword) {
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(IdcInfo::getName, keyword)
                .or().like(IdcInfo::getAddress, keyword)
                .or().like(IdcInfo::getContactName, keyword)
                .or().like(IdcInfo::getDescription, keyword)
                .or().like(IdcInfo::getProvince, keyword)
                .or().like(IdcInfo::getCity, keyword)
            );
        }
    }

    @Override
    public List<String> getSuggestions(String prefix, int limit) {
        if (!StringUtils.hasText(prefix) || prefix.length() < 1) {
            return Collections.emptyList();
        }
        return searchHistoryMapper.selectSuggestions(prefix, limit);
    }

    @Override
    public List<String> getHotKeywords(int limit) {
        List<Map<String, Object>> results = searchHistoryMapper.selectHotKeywords(limit);
        return results.stream()
            .map(m -> (String) m.get("keyword"))
            .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserSearchHistory(Long userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return searchHistoryMapper.selectUserHistory(userId, limit);
    }

    @Override
    @Async
    public void recordSearch(String keyword, Long userId) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }

        keyword = keyword.trim();

        LambdaQueryWrapper<IdcSearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IdcSearchHistory::getKeyword, keyword);
        if (userId != null) {
            wrapper.eq(IdcSearchHistory::getUserId, userId);
        } else {
            wrapper.isNull(IdcSearchHistory::getUserId);
        }

        IdcSearchHistory history = searchHistoryMapper.selectOne(wrapper);

        if (history != null) {
            history.setSearchCount(history.getSearchCount() + 1);
            history.setLastSearchTime(LocalDateTime.now());
            searchHistoryMapper.updateById(history);
        } else {
            history = new IdcSearchHistory();
            history.setKeyword(keyword);
            history.setUserId(userId);
            history.setSearchCount(1);
            history.setLastSearchTime(LocalDateTime.now());
            history.setCreateTime(LocalDateTime.now());
            searchHistoryMapper.insert(history);
        }
    }

    @Override
    public List<MultiSourceResult> multiSourceSearch(String keyword, Long userId) {
        List<MultiSourceResult> results = new ArrayList<>();

        MultiSourceResult idcResult = searchIdcSource(keyword);
        results.add(idcResult);

        MultiSourceResult attachmentResult = searchAttachmentSource(keyword);
        results.add(attachmentResult);

        if (StringUtils.hasText(keyword)) {
            recordSearch(keyword, userId);
        }

        return results;
    }

    private MultiSourceResult searchIdcSource(String keyword) {
        long startTime = System.currentTimeMillis();
        MultiSourceResult result = new MultiSourceResult();
        result.setSource("idc");
        result.setSourceName("IDC信息库");

        LambdaQueryWrapper<IdcInfo> wrapper = new LambdaQueryWrapper<>();
        buildKeywordCondition(wrapper, keyword);
        wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        wrapper.last("LIMIT 20");

        List<IdcInfo> idcList = idcInfoMapper.selectList(wrapper);
        result.setData(idcList);
        result.setCount(idcList.size());
        result.setSearchTime(System.currentTimeMillis() - startTime);

        return result;
    }

    private MultiSourceResult searchAttachmentSource(String keyword) {
        long startTime = System.currentTimeMillis();
        MultiSourceResult result = new MultiSourceResult();
        result.setSource("attachment");
        result.setSourceName("附件内容");

        if (StringUtils.hasText(keyword)) {
            LambdaQueryWrapper<IdcAttachment> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(IdcAttachment::getDescription, keyword)
                .or().like(IdcAttachment::getFileName, keyword);
            wrapper.last("LIMIT 20");

            List<IdcAttachment> attachments = attachmentMapper.selectList(wrapper);
            result.setData(attachments);
            result.setCount(attachments.size());
        } else {
            result.setData(Collections.emptyList());
            result.setCount(0);
        }

        result.setSearchTime(System.currentTimeMillis() - startTime);

        return result;
    }
}
