package com.idc.admin.controller;

import com.idc.admin.entity.SysMonitorLog;
import com.idc.admin.service.IMonitorService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/monitor")
public class MonitorController {

    @Autowired
    private IMonitorService monitorService;

    @GetMapping("/current")
    public R<Map<String, Object>> getCurrentMetrics() {
        Map<String, Object> metrics = monitorService.getCurrentMetrics();
        return R.ok(metrics);
    }

    @GetMapping("/history")
    public R<List<SysMonitorLog>> getHistoryMetrics(@RequestParam(value = "hours", defaultValue = "24") int hours) {
        List<SysMonitorLog> logs = monitorService.getHistoryMetrics(hours);
        return R.ok(logs);
    }
}
