package com.idc.admin.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class SearchRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String keyword;

    private String province;

    private String city;

    private List<Long> tagIds;

    private Integer minScore;

    private String sortField;

    private String sortOrder;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
