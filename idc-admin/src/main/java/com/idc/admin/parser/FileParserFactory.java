package com.idc.admin.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FileParserFactory {

    private final Map<String, FileParser> parserMap = new HashMap<>();

    @Autowired
    public FileParserFactory(List<FileParser> parsers) {
        for (FileParser parser : parsers) {
            parserMap.put(parser.getSupportedType().toLowerCase(), parser);
        }
    }

    public FileParser getParser(String fileType) {
        if (fileType == null) {
            return null;
        }
        return parserMap.get(fileType.toLowerCase());
    }

    public boolean isSupported(String fileType) {
        return parserMap.containsKey(fileType.toLowerCase());
    }
}
