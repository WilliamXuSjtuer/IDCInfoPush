package com.idc.admin.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MultiSourceResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private String source;

    private String sourceName;

    private Object data;

    private Integer count;

    private Long searchTime;
}
