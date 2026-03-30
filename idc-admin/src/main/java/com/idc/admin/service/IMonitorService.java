package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.SysMonitorLog;

import java.util.List;
import java.util.Map;

public interface IMonitorService extends IService<SysMonitorLog> {
    Map<String, Object> getCurrentMetrics();
    List<SysMonitorLog> getHistoryMetrics(int hours);
    void saveMetrics();
}
