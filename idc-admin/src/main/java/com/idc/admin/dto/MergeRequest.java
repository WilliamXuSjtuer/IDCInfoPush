package com.idc.admin.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MergeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long sourceId;
    private Long targetId;
    private MergeStrategy strategy;
    private String remark;

    public MergeRequest() {
    }

    public enum MergeStrategy {
        SOURCE_OVERWRITE,
        TARGET_OVERWRITE,
        FIELD_MERGE
    }
}
