package com.idc.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class RoleUpdateRequest {
    private Long id;
    @NotBlank(message = "角色名称不能为空")
    private String roleName;
    @NotBlank(message = "角色权限字符不能为空")
    private String roleKey;
    private Integer sort;
    private Integer status;
    private String remark;
    private List<Long> menuIds;
}
