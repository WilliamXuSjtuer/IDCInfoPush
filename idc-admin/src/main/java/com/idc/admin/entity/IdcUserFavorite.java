package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("idc_user_favorite")
public class IdcUserFavorite implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long idcId;
    private Integer type;
    private LocalDateTime createTime;
}
