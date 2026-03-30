package com.idc.admin.service.impl;

import com.idc.admin.service.IAlertService;
import com.idc.admin.service.IIdcNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AlertServiceImpl implements IAlertService {

    @Value("${monitor.alert.cpu-threshold:80}")
    private BigDecimal cpuThreshold;

    @Value("${monitor.alert.memory-threshold:85}")
    private BigDecimal memoryThreshold;

    @Value("${monitor.alert.disk-threshold:90}")
    private BigDecimal diskThreshold;

    @Autowired
    private IIdcNotificationService notificationService;

    @Override
    public void checkAndAlert(String metricType, BigDecimal value) {
        BigDecimal threshold = getThreshold(metricType);
        if (value.compareTo(threshold) >= 0) {
            sendAlert(metricType, value, threshold);
        }
    }

    @Override
    public void sendAlert(String metricType, BigDecimal value, BigDecimal threshold) {
        String title = "系统告警: " + getMetricTypeName(metricType);
        String content = String.format("%s使用率已达到%.2f%%，超过阈值%.2f%%，请及时处理！",
                getMetricTypeName(metricType), value, threshold);
        notificationService.sendNotificationToUser(1L, title, content);
    }

    private BigDecimal getThreshold(String metricType) {
        return switch (metricType.toLowerCase()) {
            case "cpu" -> cpuThreshold;
            case "memory" -> memoryThreshold;
            case "disk" -> diskThreshold;
            default -> new BigDecimal("100");
        };
    }

    private String getMetricTypeName(String metricType) {
        return switch (metricType.toLowerCase()) {
            case "cpu" -> "CPU";
            case "memory" -> "内存";
            case "disk" -> "磁盘";
            default -> metricType;
        };
    }
}
