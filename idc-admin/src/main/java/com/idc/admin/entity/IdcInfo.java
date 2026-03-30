package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_info")
public class IdcInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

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
    private String powerInfo;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer reliabilityScore;
    private Integer status;
    private String source;
    private String remark;
}
