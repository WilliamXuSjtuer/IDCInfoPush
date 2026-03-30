package com.idc.admin.parser;

import java.io.InputStream;

public interface FileParser {
    String parse(InputStream inputStream) throws Exception;
    String getSupportedType();
}
