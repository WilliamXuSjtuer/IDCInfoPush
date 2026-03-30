package com.idc.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idc.admin.dto.MultiSourceResult;
import com.idc.admin.dto.SearchRequest;
import com.idc.admin.dto.SearchResult;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.service.ISearchService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private ISearchService searchService;

    @PostMapping
    public R<SearchResult> search(@RequestBody SearchRequest request, @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return R.ok(searchService.search(request, userId));
    }

    @GetMapping("/suggest")
    public R<List<String>> suggestions(
            @RequestParam("prefix") String prefix,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return R.ok(searchService.getSuggestions(prefix, limit));
    }

    @GetMapping("/hot")
    public R<List<String>> hotKeywords(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        return R.ok(searchService.getHotKeywords(limit));
    }

    @GetMapping("/history")
    public R<List<String>> searchHistory(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return R.ok(searchService.getUserSearchHistory(userId, limit));
    }

    @GetMapping("/multi-source")
    public R<List<MultiSourceResult>> multiSourceSearch(
            @RequestParam("keyword") String keyword,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return R.ok(searchService.multiSourceSearch(keyword, userId));
    }

    @PostMapping("/advanced")
    public R<Page<IdcInfo>> advancedSearch(@RequestBody SearchRequest request) {
        return R.ok(searchService.advancedSearch(request));
    }
}
