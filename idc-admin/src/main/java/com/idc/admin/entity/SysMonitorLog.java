package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_monitor_log")
public class SysMonitorLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String serverName;
    private BigDecimal cpuUsage;
    private BigDecimal memoryUsage;
    private BigDecimal diskUsage;
    private Long networkIn;
    private Long networkOut;
    private LocalDateTime createTime;
}
