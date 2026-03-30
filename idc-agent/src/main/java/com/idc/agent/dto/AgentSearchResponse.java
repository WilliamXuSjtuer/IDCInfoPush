package com.idc.agent.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AgentSearchResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String keyword;
    private List<String> intents;
    private List<IdcSearchResult> results;
    private Integer total;
    private String searchStrategy;
    private Long executeTime;

    public AgentSearchResponse() {
    }
}
