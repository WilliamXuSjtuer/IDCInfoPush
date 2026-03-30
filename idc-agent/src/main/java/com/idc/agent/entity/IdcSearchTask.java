package com.idc.agent.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("idc_search_task")
public class IdcSearchTask implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String keyword;
    private Integer taskType;
    private Integer status;
    private String result;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
}
