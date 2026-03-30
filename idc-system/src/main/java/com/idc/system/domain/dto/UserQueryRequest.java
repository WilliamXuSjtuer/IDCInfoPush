package com.idc.system.domain.dto;

import lombok.Data;

@Data
public class UserQueryRequest {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String username;
    private String nickName;
    private String phone;
    private Integer status;
    private Long deptId;
}
