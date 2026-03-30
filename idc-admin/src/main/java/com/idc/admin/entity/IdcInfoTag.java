package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("idc_info_tag")
public class IdcInfoTag implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idcId;
    private Long tagId;
    private LocalDateTime createTime;
}
