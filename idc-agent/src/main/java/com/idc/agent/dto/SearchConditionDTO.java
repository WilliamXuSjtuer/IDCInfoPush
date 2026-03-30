package com.idc.agent.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class SearchConditionDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String keyword;
    private String province;
    private String city;
    private List<Long> tagIds;
    private Integer minScore;
    private String sortBy;
    private String sortOrder;
    private Boolean latest;
    private Boolean recommend;
    private Integer pageSize;
    private Integer pageNum;

    public SearchConditionDTO() {
        this.pageSize = 10;
        this.pageNum = 1;
        this.sortBy = "relevance";
        this.sortOrder = "desc";
    }
}
