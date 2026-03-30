package com.idc.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private Long id;
    private String nickName;
    private String phone;
    private String email;
}
