package com.idc.admin.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CompareResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long sourceId;
    private String sourceName;
    private Long targetId;
    private String targetName;
    private List<FieldDiff> fieldDiffs;
    private Double overallSimilarity;
    private Boolean hasConflict;

    public CompareResult() {
    }

    @Data
    public static class FieldDiff implements Serializable {
        private String fieldName;
        private String fieldLabel;
        private String sourceValue;
        private String targetValue;
        private Boolean isConflict;

        public FieldDiff() {
        }
    }
}
