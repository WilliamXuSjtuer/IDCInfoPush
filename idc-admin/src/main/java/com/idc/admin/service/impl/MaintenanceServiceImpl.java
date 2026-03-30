package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.dto.CompareResult;
import com.idc.admin.dto.MergeRequest;
import com.idc.admin.dto.SimilarIdcResult;
import com.idc.admin.entity.IdcDataConflict;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.SysBackupRecord;
import com.idc.admin.mapper.IdcDataConflictMapper;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.mapper.SysBackupRecordMapper;
import com.idc.admin.service.IMaintenanceService;
import com.idc.common.core.exception.ServiceException;
import com.idc.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MaintenanceServiceImpl implements IMaintenanceService {

    private static final double SIMILARITY_THRESHOLD = 0.7;
    private static final double CONFLICT_THRESHOLD = 0.5;
    private static final Map<String, String> FIELD_LABELS = new LinkedHashMap<>();
    
    static {
        FIELD_LABELS.put("name", "名称");
        FIELD_LABELS.put("address", "地址");
        FIELD_LABELS.put("province", "省份");
        FIELD_LABELS.put("city", "城市");
        FIELD_LABELS.put("district", "区县");
        FIELD_LABELS.put("contactName", "联系人");
        FIELD_LABELS.put("contactPhone", "联系电话");
        FIELD_LABELS.put("contactEmail", "联系邮箱");
        FIELD_LABELS.put("website", "网站");
        FIELD_LABELS.put("description", "描述");
    }

    @Value("${backup.path:./backups}")
    private String backupPath;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    @Autowired
    private IdcInfoMapper idcInfoMapper;

    @Autowired
    private IdcDataConflictMapper conflictMapper;

    @Autowired
    private SysBackupRecordMapper backupRecordMapper;

    @Override
    @Transactional
    public String createBackup() {
        try {
            Path backupDir = Paths.get(backupPath);
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "idc_backup_" + timestamp + ".sql";
            String filePath = backupDir.resolve(fileName).toString();
            String dbName = extractDatabaseName(datasourceUrl);
            
            SysBackupRecord record = new SysBackupRecord();
            record.setFileName(fileName);
            record.setFilePath(filePath);
            record.setBackupType(1);
            record.setStatus(0);
            record.setCreateBy(SecurityUtils.getUserId());
            backupRecordMapper.insert(record);
            
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-u" + datasourceUsername,
                    "-p" + datasourcePassword,
                    "--databases", dbName,
                    "-r", filePath
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                File file = new File(filePath);
                record.setFileSize(file.length());
                record.setStatus(1);
                backupRecordMapper.updateById(record);
                return fileName;
            } else {
                record.setStatus(2);
                record.setRemark("备份失败，退出码: " + exitCode);
                backupRecordMapper.updateById(record);
                throw new ServiceException("备份失败，退出码: " + exitCode);
            }
        } catch (Exception e) {
            throw new ServiceException("创建备份失败: " + e.getMessage());
        }
    }

    @Override
    public List<SysBackupRecord> listBackups() {
        return backupRecordMapper.selectList(
            new LambdaQueryWrapper<SysBackupRecord>()
                .orderByDesc(SysBackupRecord::getCreateTime)
        );
    }

    @Override
    @Transactional
    public void restoreBackup(String fileName) {
        try {
            SysBackupRecord record = backupRecordMapper.selectOne(
                new LambdaQueryWrapper<SysBackupRecord>()
                    .eq(SysBackupRecord::getFileName, fileName)
            );
            if (record == null) {
                throw new ServiceException("备份记录不存在: " + fileName);
            }
            
            Path filePath = Paths.get(record.getFilePath());
            if (!Files.exists(filePath)) {
                throw new ServiceException("备份文件不存在: " + fileName);
            }
            
            String dbName = extractDatabaseName(datasourceUrl);
            ProcessBuilder pb = new ProcessBuilder(
                    "mysql",
                    "-u" + datasourceUsername,
                    "-p" + datasourcePassword,
                    dbName,
                    "-e", "source " + filePath.toString()
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new ServiceException("恢复失败，退出码: " + exitCode);
            }
        } catch (Exception e) {
            throw new ServiceException("恢复备份失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteBackup(String fileName) {
        try {
            SysBackupRecord record = backupRecordMapper.selectOne(
                new LambdaQueryWrapper<SysBackupRecord>()
                    .eq(SysBackupRecord::getFileName, fileName)
            );
            if (record != null) {
                Path filePath = Paths.get(record.getFilePath());
                Files.deleteIfExists(filePath);
                backupRecordMapper.deleteById(record.getId());
            }
        } catch (IOException e) {
            throw new ServiceException("删除备份失败: " + e.getMessage());
        }
    }

    @Override
    public double calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0.0;
        }
        return cosineSimilarity(text1, text2);
    }

    @Override
    public List<SimilarIdcResult> detectSimilarIdc(Double threshold) {
        if (threshold == null) {
            threshold = SIMILARITY_THRESHOLD;
        }
        
        List<IdcInfo> allIdc = idcInfoMapper.selectList(
            new LambdaQueryWrapper<IdcInfo>().eq(IdcInfo::getDeleted, 0)
        );
        
        List<SimilarIdcResult> results = new ArrayList<>();
        Set<String> processedPairs = new HashSet<>();
        
        for (int i = 0; i < allIdc.size(); i++) {
            for (int j = i + 1; j < allIdc.size(); j++) {
                IdcInfo idc1 = allIdc.get(i);
                IdcInfo idc2 = allIdc.get(j);
                
                String pairKey = Math.min(idc1.getId(), idc2.getId()) + "_" + Math.max(idc1.getId(), idc2.getId());
                if (processedPairs.contains(pairKey)) {
                    continue;
                }
                processedPairs.add(pairKey);
                
                double similarity = calculateIdcSimilarity(idc1, idc2);
                
                if (similarity >= threshold) {
                    SimilarIdcResult result = new SimilarIdcResult();
                    result.setIdcId1(idc1.getId());
                    result.setName1(idc1.getName());
                    result.setIdcId2(idc2.getId());
                    result.setName2(idc2.getName());
                    result.setSimilarity(similarity);
                    result.setSimilarityDetail(buildSimilarityDetail(idc1, idc2));
                    results.add(result);
                }
            }
        }
        
        return results.stream()
                .sorted(Comparator.comparing(SimilarIdcResult::getSimilarity).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public CompareResult compareIdcInfo(Long sourceId, Long targetId) {
        IdcInfo source = idcInfoMapper.selectById(sourceId);
        IdcInfo target = idcInfoMapper.selectById(targetId);
        
        if (source == null || target == null) {
            throw new ServiceException("IDC信息不存在");
        }
        
        CompareResult result = new CompareResult();
        result.setSourceId(sourceId);
        result.setSourceName(source.getName());
        result.setTargetId(targetId);
        result.setTargetName(target.getName());
        
        List<CompareResult.FieldDiff> fieldDiffs = new ArrayList<>();
        boolean hasConflict = false;
        
        fieldDiffs.add(createFieldDiff("name", "名称", source.getName(), target.getName()));
        fieldDiffs.add(createFieldDiff("address", "地址", source.getAddress(), target.getAddress()));
        fieldDiffs.add(createFieldDiff("province", "省份", source.getProvince(), target.getProvince()));
        fieldDiffs.add(createFieldDiff("city", "城市", source.getCity(), target.getCity()));
        fieldDiffs.add(createFieldDiff("district", "区县", source.getDistrict(), target.getDistrict()));
        fieldDiffs.add(createFieldDiff("contactName", "联系人", source.getContactName(), target.getContactName()));
        fieldDiffs.add(createFieldDiff("contactPhone", "联系电话", source.getContactPhone(), target.getContactPhone()));
        fieldDiffs.add(createFieldDiff("contactEmail", "联系邮箱", source.getContactEmail(), target.getContactEmail()));
        fieldDiffs.add(createFieldDiff("website", "网站", source.getWebsite(), target.getWebsite()));
        fieldDiffs.add(createFieldDiff("description", "描述", source.getDescription(), target.getDescription()));
        
        for (CompareResult.FieldDiff diff : fieldDiffs) {
            if (diff.getIsConflict()) {
                hasConflict = true;
            }
        }
        
        result.setFieldDiffs(fieldDiffs);
        result.setOverallSimilarity(calculateIdcSimilarity(source, target));
        result.setHasConflict(hasConflict);
        
        return result;
    }

    @Override
    @Transactional
    public void mergeIdcInfo(MergeRequest request) {
        IdcInfo source = idcInfoMapper.selectById(request.getSourceId());
        IdcInfo target = idcInfoMapper.selectById(request.getTargetId());
        
        if (source == null || target == null) {
            throw new ServiceException("IDC信息不存在");
        }
        
        IdcInfo merged = new IdcInfo();
        merged.setId(target.getId());
        
        switch (request.getStrategy()) {
            case SOURCE_OVERWRITE:
                copyIdcInfo(source, merged);
                merged.setId(target.getId());
                break;
            case TARGET_OVERWRITE:
                copyIdcInfo(target, merged);
                break;
            case FIELD_MERGE:
                copyIdcInfo(target, merged);
                if (source.getName() != null && !source.getName().isEmpty()) {
                    merged.setName(source.getName());
                }
                if (source.getAddress() != null && !source.getAddress().isEmpty()) {
                    merged.setAddress(source.getAddress());
                }
                if (source.getContactName() != null && !source.getContactName().isEmpty()) {
                    merged.setContactName(source.getContactName());
                }
                if (source.getContactPhone() != null && !source.getContactPhone().isEmpty()) {
                    merged.setContactPhone(source.getContactPhone());
                }
                if (source.getContactEmail() != null && !source.getContactEmail().isEmpty()) {
                    merged.setContactEmail(source.getContactEmail());
                }
                break;
        }
        
        merged.setUpdateTime(LocalDateTime.now());
        merged.setUpdateBy(SecurityUtils.getUserId());
        idcInfoMapper.updateById(merged);
        
        source.setDeleted(1);
        source.setUpdateTime(LocalDateTime.now());
        source.setUpdateBy(SecurityUtils.getUserId());
        source.setRemark("已合并到IDC[" + target.getId() + "]: " + request.getRemark());
        idcInfoMapper.updateById(source);
    }

    @Override
    @Transactional
    public void detectAndRecordConflicts() {
        List<IdcInfo> allIdc = idcInfoMapper.selectList(
            new LambdaQueryWrapper<IdcInfo>().eq(IdcInfo::getDeleted, 0)
        );
        
        for (int i = 0; i < allIdc.size(); i++) {
            for (int j = i + 1; j < allIdc.size(); j++) {
                IdcInfo idc1 = allIdc.get(i);
                IdcInfo idc2 = allIdc.get(j);
                
                if (hasNameConflict(idc1, idc2)) {
                    createConflictRecord(idc1, idc2, "NAME_CONFLICT", "名称相同但其他信息不一致");
                }
                
                if (hasContactConflict(idc1, idc2)) {
                    createConflictRecord(idc1, idc2, "CONTACT_CONFLICT", "联系方式相同但名称不同");
                }
            }
        }
    }

    @Override
    public List<IdcDataConflict> listConflicts(Integer status) {
        LambdaQueryWrapper<IdcDataConflict> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(IdcDataConflict::getStatus, status);
        }
        wrapper.orderByDesc(IdcDataConflict::getCreateTime);
        return conflictMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void resolveConflict(Long conflictId, Integer resolution) {
        IdcDataConflict conflict = conflictMapper.selectById(conflictId);
        if (conflict == null) {
            throw new ServiceException("冲突记录不存在");
        }
        
        conflict.setStatus(resolution);
        conflict.setResolveBy(SecurityUtils.getUserId());
        conflict.setResolveTime(LocalDateTime.now());
        conflictMapper.updateById(conflict);
    }

    private CompareResult.FieldDiff createFieldDiff(String fieldName, String fieldLabel, String sourceValue, String targetValue) {
        CompareResult.FieldDiff diff = new CompareResult.FieldDiff();
        diff.setFieldName(fieldName);
        diff.setFieldLabel(fieldLabel);
        diff.setSourceValue(sourceValue != null ? sourceValue : "");
        diff.setTargetValue(targetValue != null ? targetValue : "");
        
        boolean isDifferent = !Objects.equals(sourceValue, targetValue);
        diff.setIsConflict(isDifferent);
        
        return diff;
    }

    private double calculateIdcSimilarity(IdcInfo idc1, IdcInfo idc2) {
        double totalScore = 0.0;
        double totalWeight = 0.0;
        
        totalScore += calculateFieldSimilarity(idc1.getName(), idc2.getName()) * 3.0;
        totalWeight += 3.0;
        
        totalScore += calculateFieldSimilarity(idc1.getAddress(), idc2.getAddress()) * 2.0;
        totalWeight += 2.0;
        
        totalScore += calculateFieldSimilarity(idc1.getCity(), idc2.getCity()) * 1.5;
        totalWeight += 1.5;
        
        totalScore += calculateFieldSimilarity(idc1.getContactPhone(), idc2.getContactPhone()) * 2.0;
        totalWeight += 2.0;
        
        totalScore += calculateFieldSimilarity(idc1.getContactEmail(), idc2.getContactEmail()) * 1.5;
        totalWeight += 1.5;
        
        totalScore += calculateFieldSimilarity(idc1.getDescription(), idc2.getDescription()) * 1.0;
        totalWeight += 1.0;
        
        return totalWeight > 0 ? totalScore / totalWeight : 0.0;
    }

    private double calculateFieldSimilarity(String value1, String value2) {
        if (value1 == null && value2 == null) {
            return 1.0;
        }
        if (value1 == null || value2 == null) {
            return 0.0;
        }
        if (value1.equals(value2)) {
            return 1.0;
        }
        return cosineSimilarity(value1, value2);
    }

    private String buildSimilarityDetail(IdcInfo idc1, IdcInfo idc2) {
        StringBuilder sb = new StringBuilder();
        sb.append("名称相似度: ").append(String.format("%.2f", calculateFieldSimilarity(idc1.getName(), idc2.getName()))).append("; ");
        sb.append("地址相似度: ").append(String.format("%.2f", calculateFieldSimilarity(idc1.getAddress(), idc2.getAddress()))).append("; ");
        sb.append("联系方式相似度: ").append(String.format("%.2f", calculateFieldSimilarity(idc1.getContactPhone(), idc2.getContactPhone())));
        return sb.toString();
    }

    private boolean hasNameConflict(IdcInfo idc1, IdcInfo idc2) {
        if (idc1.getName() == null || idc2.getName() == null) {
            return false;
        }
        if (idc1.getName().equals(idc2.getName())) {
            return !Objects.equals(idc1.getAddress(), idc2.getAddress()) ||
                   !Objects.equals(idc1.getContactPhone(), idc2.getContactPhone());
        }
        return false;
    }

    private boolean hasContactConflict(IdcInfo idc1, IdcInfo idc2) {
        if (idc1.getContactPhone() != null && idc1.getContactPhone().equals(idc2.getContactPhone())) {
            return !Objects.equals(idc1.getName(), idc2.getName());
        }
        if (idc1.getContactEmail() != null && idc1.getContactEmail().equals(idc2.getContactEmail())) {
            return !Objects.equals(idc1.getName(), idc2.getName());
        }
        return false;
    }

    private void createConflictRecord(IdcInfo idc1, IdcInfo idc2, String conflictType, String description) {
        Long count = conflictMapper.selectCount(
            new LambdaQueryWrapper<IdcDataConflict>()
                .eq(IdcDataConflict::getIdcId, idc1.getId())
                .eq(IdcDataConflict::getConflictType, conflictType)
                .eq(IdcDataConflict::getStatus, 0)
        );
        if (count > 0) {
            return;
        }
        
        IdcDataConflict conflict = new IdcDataConflict();
        conflict.setIdcId(idc1.getId());
        conflict.setConflictType(conflictType);
        conflict.setSourceData(buildIdcJson(idc1));
        conflict.setConflictData(buildIdcJson(idc2));
        conflict.setStatus(0);
        conflict.setCreateTime(LocalDateTime.now());
        conflict.setRemark(description);
        conflictMapper.insert(conflict);
    }

    private String buildIdcJson(IdcInfo idc) {
        return String.format("{\"id\":%d,\"name\":\"%s\",\"address\":\"%s\",\"city\":\"%s\",\"contactPhone\":\"%s\"}",
            idc.getId(),
            idc.getName() != null ? idc.getName() : "",
            idc.getAddress() != null ? idc.getAddress() : "",
            idc.getCity() != null ? idc.getCity() : "",
            idc.getContactPhone() != null ? idc.getContactPhone() : ""
        );
    }

    private void copyIdcInfo(IdcInfo source, IdcInfo target) {
        target.setName(source.getName());
        target.setAddress(source.getAddress());
        target.setProvince(source.getProvince());
        target.setCity(source.getCity());
        target.setDistrict(source.getDistrict());
        target.setContactName(source.getContactName());
        target.setContactPhone(source.getContactPhone());
        target.setContactEmail(source.getContactEmail());
        target.setWebsite(source.getWebsite());
        target.setDescription(source.getDescription());
        target.setLatitude(source.getLatitude());
        target.setLongitude(source.getLongitude());
        target.setReliabilityScore(source.getReliabilityScore());
        target.setSource(source.getSource());
    }

    private double cosineSimilarity(String text1, String text2) {
        Map<String, Integer> freq1 = getWordFrequency(text1);
        Map<String, Integer> freq2 = getWordFrequency(text2);
        Set<String> allWords = new HashSet<>();
        allWords.addAll(freq1.keySet());
        allWords.addAll(freq2.keySet());
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        for (String word : allWords) {
            int count1 = freq1.getOrDefault(word, 0);
            int count2 = freq2.getOrDefault(word, 0);
            dotProduct += count1 * count2;
            norm1 += count1 * count1;
            norm2 += count2 * count2;
        }
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private Map<String, Integer> getWordFrequency(String text) {
        Map<String, Integer> freq = new HashMap<>();
        String[] words = text.toLowerCase().split("\\s+");
        for (String word : words) {
            if (word.length() > 0) {
                freq.put(word, freq.getOrDefault(word, 0) + 1);
            }
        }
        return freq;
    }

    private String extractDatabaseName(String url) {
        int lastSlash = url.lastIndexOf('/');
        int questionMark = url.indexOf('?', lastSlash);
        if (questionMark > 0) {
            return url.substring(lastSlash + 1, questionMark);
        }
        return url.substring(lastSlash + 1);
    }
}
