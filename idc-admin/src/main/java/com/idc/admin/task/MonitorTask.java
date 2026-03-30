package com.idc.admin.task;

import com.idc.admin.service.IAlertService;
import com.idc.admin.service.IMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class MonitorTask {

    @Autowired
    private IMonitorService monitorService;

    @Autowired
    private IAlertService alertService;

    @Scheduled(fixedRate = 60000)
    public void collectMetrics() {
        monitorService.saveMetrics();
    }

    @Scheduled(fixedRate = 300000)
    public void checkSystemAlert() {
        Map<String, Object> metrics = monitorService.getCurrentMetrics();
        if (metrics.get("cpuUsage") != null) {
            alertService.checkAndAlert("cpu", (BigDecimal) metrics.get("cpuUsage"));
        }
        if (metrics.get("memoryUsage") != null) {
            alertService.checkAndAlert("memory", (BigDecimal) metrics.get("memoryUsage"));
        }
        if (metrics.get("diskUsage") != null) {
            alertService.checkAndAlert("disk", (BigDecimal) metrics.get("diskUsage"));
        }
    }
}
