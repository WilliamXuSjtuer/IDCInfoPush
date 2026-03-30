package com.idc.admin.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SimilarIdcResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idcId1;
    private String name1;
    private Long idcId2;
    private String name2;
    private Double similarity;
    private String similarityDetail;

    public SimilarIdcResult() {
    }
}
