package com.idc.common.security.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String password;
    private Long deptId;
    private String nickName;
    private String email;
    private String phone;
    private Integer status;
    private Long[] roles;
    private String[] permissions;
}
