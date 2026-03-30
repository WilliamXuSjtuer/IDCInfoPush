package com.idc.admin.service;

import com.idc.admin.dto.CompareResult;
import com.idc.admin.dto.MergeRequest;
import com.idc.admin.dto.SimilarIdcResult;
import com.idc.admin.entity.IdcDataConflict;
import com.idc.admin.entity.SysBackupRecord;

import java.util.List;

public interface IMaintenanceService {
    String createBackup();
    List<SysBackupRecord> listBackups();
    void restoreBackup(String fileName);
    void deleteBackup(String fileName);
    double calculateSimilarity(String text1, String text2);
    
    List<SimilarIdcResult> detectSimilarIdc(Double threshold);
    
    CompareResult compareIdcInfo(Long sourceId, Long targetId);
    
    void mergeIdcInfo(MergeRequest request);
    
    void detectAndRecordConflicts();
    
    List<IdcDataConflict> listConflicts(Integer status);
    
    void resolveConflict(Long conflictId, Integer resolution);
}
