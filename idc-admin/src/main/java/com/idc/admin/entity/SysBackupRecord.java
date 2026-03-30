package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_backup_record")
public class SysBackupRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String fileName;
    private String filePath;
    private Long fileSize;
    private Integer backupType;
    private Integer status;
    private String remark;
}
