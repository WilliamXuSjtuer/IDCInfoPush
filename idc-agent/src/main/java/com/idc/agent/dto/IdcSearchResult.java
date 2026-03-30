package com.idc.agent.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class IdcSearchResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String address;
    private String province;
    private String city;
    private String district;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String website;
    private String description;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer reliabilityScore;
    private Integer status;
    private String source;
    private List<String> tags;
    private Double relevanceScore;
    private String matchReason;

    public IdcSearchResult() {
    }
}
