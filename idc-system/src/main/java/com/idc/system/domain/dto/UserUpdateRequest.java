package com.idc.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private Long id;
    @NotBlank(message = "用户名不能为空")
    private String username;
    private String nickName;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private Long deptId;
    private String password;
    private String remark;
}
