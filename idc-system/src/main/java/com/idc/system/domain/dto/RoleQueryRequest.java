package com.idc.system.domain.dto;

import lombok.Data;

@Data
public class RoleQueryRequest {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String roleName;
    private String roleKey;
    private Integer status;
}
