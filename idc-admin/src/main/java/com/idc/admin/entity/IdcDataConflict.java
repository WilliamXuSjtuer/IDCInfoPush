package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_data_conflict")
public class IdcDataConflict extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long idcId;
    private String conflictType;
    private String sourceData;
    private String conflictData;
    private Integer status;
    private String remark;
    private Long resolveBy;
    private LocalDateTime resolveTime;
}
