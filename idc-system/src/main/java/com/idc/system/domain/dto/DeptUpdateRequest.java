package com.idc.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeptUpdateRequest {
    private Long id;
    @NotBlank(message = "部门名称不能为空")
    private String deptName;
    private Long parentId;
    private Integer sort;
    private String leader;
    private String phone;
    private String email;
    private Integer status;
    private String remark;
}
