package com.idc.system.domain.dto;

import lombok.Data;

@Data
public class DeptQueryRequest {
    private String deptName;
    private Integer status;
}
