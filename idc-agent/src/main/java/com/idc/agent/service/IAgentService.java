package com.idc.agent.service;

import com.idc.agent.dto.AgentSearchResponse;
import com.idc.agent.entity.IdcSearchTask;

import java.util.List;

public interface IAgentService {
    IdcSearchTask createSearchTask(String keyword, Long userId);
    IdcSearchTask getTaskById(Long id);
    List<IdcSearchTask> getTasksByUserId(Long userId);
    AgentSearchResponse executeSearch(String keyword, Long userId);
    void executeSearchTask(Long taskId);
    void cancelTask(Long taskId);
    List<String> parseKeywordIntent(String keyword);
}
