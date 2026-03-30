package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.SysMonitorLog;
import com.idc.admin.mapper.SysMonitorLogMapper;
import com.idc.admin.service.IMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MonitorServiceImpl extends ServiceImpl<SysMonitorLogMapper, SysMonitorLog> implements IMonitorService {

    @Autowired
    private SysMonitorLogMapper monitorLogMapper;

    @Override
    public Map<String, Object> getCurrentMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        OperatingSystem os = systemInfo.getOperatingSystem();

        CentralProcessor processor = hardware.getProcessor();
        double cpuLoad = processor.getSystemLoadAverage(1)[0];
        if (cpuLoad < 0) {
            long[][] prevTicks = processor.getProcessorCpuLoadTicks();
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            double[] load = processor.getProcessorCpuLoadBetweenTicks(prevTicks);
            cpuLoad = load[0] * 100;
        }
        metrics.put("cpuUsage", BigDecimal.valueOf(cpuLoad).setScale(2, RoundingMode.HALF_UP));

        GlobalMemory memory = hardware.getMemory();
        long totalMemory = memory.getTotal();
        long availableMemory = memory.getAvailable();
        double memoryUsage = (double) (totalMemory - availableMemory) / totalMemory * 100;
        metrics.put("memoryUsage", BigDecimal.valueOf(memoryUsage).setScale(2, RoundingMode.HALF_UP));
        metrics.put("totalMemory", totalMemory);
        metrics.put("usedMemory", totalMemory - availableMemory);

        FileSystem fileSystem = os.getFileSystem();
        List<OSFileStore> fileStores = fileSystem.getFileStores();
        long totalDisk = 0;
        long usedDisk = 0;
        for (OSFileStore store : fileStores) {
            totalDisk += store.getTotalSpace();
            usedDisk += store.getTotalSpace() - store.getUsableSpace();
        }
        double diskUsage = totalDisk > 0 ? (double) usedDisk / totalDisk * 100 : 0;
        metrics.put("diskUsage", BigDecimal.valueOf(diskUsage).setScale(2, RoundingMode.HALF_UP));
        metrics.put("totalDisk", totalDisk);
        metrics.put("usedDisk", usedDisk);

        metrics.put("jvmMemory", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        metrics.put("jvmMaxMemory", Runtime.getRuntime().maxMemory());
        metrics.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        metrics.put("serverTime", LocalDateTime.now());

        return metrics;
    }

    @Override
    public List<SysMonitorLog> getHistoryMetrics(int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return monitorLogMapper.selectList(new LambdaQueryWrapper<SysMonitorLog>()
                .ge(SysMonitorLog::getCreateTime, startTime)
                .orderByDesc(SysMonitorLog::getCreateTime));
    }

    @Override
    public void saveMetrics() {
        Map<String, Object> metrics = getCurrentMetrics();
        SysMonitorLog log = new SysMonitorLog();
        log.setServerName("localhost");
        log.setCpuUsage((BigDecimal) metrics.get("cpuUsage"));
        log.setMemoryUsage((BigDecimal) metrics.get("memoryUsage"));
        log.setDiskUsage((BigDecimal) metrics.get("diskUsage"));
        log.setNetworkIn(0L);
        log.setNetworkOut(0L);
        log.setCreateTime(LocalDateTime.now());
        monitorLogMapper.insert(log);
    }
}
