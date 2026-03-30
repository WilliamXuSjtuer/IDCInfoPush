package com.idc.admin.dto;

import com.idc.admin.entity.IdcInfo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class SearchResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<IdcInfo> records;

    private Long total;

    private Integer pageNum;

    private Integer pageSize;

    private List<String> suggestions;

    private List<String> hotKeywords;

    private Long searchTime;
}
