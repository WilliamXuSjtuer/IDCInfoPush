package com.idc.common.utils;

import java.util.UUID;

public class UUIDUtils {
    public static String randomUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String randomUUID(boolean withDash) {
        return withDash ? UUID.randomUUID().toString() : randomUUID();
    }
}
