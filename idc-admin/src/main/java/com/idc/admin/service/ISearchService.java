package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idc.admin.dto.MultiSourceResult;
import com.idc.admin.dto.SearchRequest;
import com.idc.admin.dto.SearchResult;
import com.idc.admin.entity.IdcInfo;

import java.util.List;

public interface ISearchService {

    SearchResult search(SearchRequest request, Long userId);

    List<String> getSuggestions(String prefix, int limit);

    List<String> getHotKeywords(int limit);

    List<String> getUserSearchHistory(Long userId, int limit);

    void recordSearch(String keyword, Long userId);

    List<MultiSourceResult> multiSourceSearch(String keyword, Long userId);

    Page<IdcInfo> advancedSearch(SearchRequest request);
}
