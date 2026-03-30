package com.idc.admin.controller;

import com.idc.admin.dto.CompareResult;
import com.idc.admin.dto.MergeRequest;
import com.idc.admin.dto.SimilarIdcResult;
import com.idc.admin.entity.IdcDataConflict;
import com.idc.admin.entity.SysBackupRecord;
import com.idc.admin.service.IMaintenanceService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/idc/maintenance")
public class MaintenanceController {

    @Autowired
    private IMaintenanceService maintenanceService;

    @PostMapping("/backup")
    public R<String> createBackup() {
        String fileName = maintenanceService.createBackup();
        return R.ok(fileName, "备份成功");
    }

    @GetMapping("/backups")
    public R<List<SysBackupRecord>> listBackups() {
        List<SysBackupRecord> backups = maintenanceService.listBackups();
        return R.ok(backups);
    }

    @PostMapping("/restore/{fileName}")
    public R<Void> restoreBackup(@PathVariable String fileName) {
        maintenanceService.restoreBackup(fileName);
        return R.ok(null, "恢复成功");
    }

    @DeleteMapping("/backup/{fileName}")
    public R<Void> deleteBackup(@PathVariable String fileName) {
        maintenanceService.deleteBackup(fileName);
        return R.ok(null, "删除成功");
    }

    @GetMapping("/similarity")
    public R<Double> calculateSimilarity(@RequestParam("text1") String text1, @RequestParam("text2") String text2) {
        double similarity = maintenanceService.calculateSimilarity(text1, text2);
        return R.ok(similarity);
    }

    @GetMapping("/similar")
    public R<List<SimilarIdcResult>> detectSimilarIdc(
            @RequestParam(value = "threshold", required = false) Double threshold) {
        List<SimilarIdcResult> results = maintenanceService.detectSimilarIdc(threshold);
        return R.ok(results);
    }

    @GetMapping("/compare")
    public R<CompareResult> compareIdcInfo(
            @RequestParam("sourceId") Long sourceId,
            @RequestParam("targetId") Long targetId) {
        CompareResult result = maintenanceService.compareIdcInfo(sourceId, targetId);
        return R.ok(result);
    }

    @PostMapping("/merge")
    public R<Void> mergeIdcInfo(@RequestBody MergeRequest request) {
        maintenanceService.mergeIdcInfo(request);
        return R.ok(null, "合并成功");
    }

    @PostMapping("/conflicts/detect")
    public R<Void> detectConflicts() {
        maintenanceService.detectAndRecordConflicts();
        return R.ok(null, "冲突检测完成");
    }

    @GetMapping("/conflicts")
    public R<List<IdcDataConflict>> listConflicts(
            @RequestParam(value = "status", required = false) Integer status) {
        List<IdcDataConflict> conflicts = maintenanceService.listConflicts(status);
        return R.ok(conflicts);
    }

    @PostMapping("/conflict/{conflictId}/resolve")
    public R<Void> resolveConflict(
            @PathVariable Long conflictId,
            @RequestParam("resolution") Integer resolution) {
        maintenanceService.resolveConflict(conflictId, resolution);
        return R.ok(null, "冲突已解决");
    }
}
