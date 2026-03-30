package com.idc.common.enums;

import lombok.Getter;

@Getter
public enum CommonStatus {
    NORMAL(0, "正常"),
    DISABLED(1, "禁用"),
    DELETED(2, "已删除");

    private final int code;
    private final String desc;

    CommonStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
