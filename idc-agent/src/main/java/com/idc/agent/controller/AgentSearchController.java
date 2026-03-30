package com.idc.agent.controller;

import com.idc.agent.dto.AgentSearchResponse;
import com.idc.agent.entity.IdcSearchTask;
import com.idc.agent.service.IAgentService;
import com.idc.common.core.domain.R;
import com.idc.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agent/search")
public class AgentSearchController {

    @Autowired
    private IAgentService agentService;

    @PostMapping
    public R<AgentSearchResponse> search(@RequestBody String keyword) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        AgentSearchResponse response = agentService.executeSearch(keyword, userId);
        return R.ok(response, "搜索完成");
    }

    @GetMapping("/task/{id}")
    public R<IdcSearchTask> getTask(@PathVariable Long id) {
        IdcSearchTask task = agentService.getTaskById(id);
        return R.ok(task);
    }

    @GetMapping("/tasks")
    public R<List<IdcSearchTask>> getTasks() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        List<IdcSearchTask> tasks = agentService.getTasksByUserId(userId);
        return R.ok(tasks);
    }

    @PostMapping("/task")
    public R<IdcSearchTask> createTask(@RequestBody String keyword) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        IdcSearchTask task = agentService.createSearchTask(keyword, userId);
        executeTaskAsync(task.getId());
        return R.ok(task, "搜索任务创建成功");
    }

    @PostMapping("/task/{id}/execute")
    public R<Void> executeTask(@PathVariable Long id) {
        executeTaskAsync(id);
        return R.ok(null, "任务已开始执行");
    }

    @PostMapping("/task/{id}/cancel")
    public R<Void> cancelTask(@PathVariable Long id) {
        agentService.cancelTask(id);
        return R.ok(null, "任务已取消");
    }

    @GetMapping("/intent")
    public R<List<String>> parseIntent(@RequestParam(value = "keyword") String keyword) {
        List<String> intents = agentService.parseKeywordIntent(keyword);
        return R.ok(intents);
    }

    @Async
    private void executeTaskAsync(Long taskId) {
        agentService.executeSearchTask(taskId);
    }
}
