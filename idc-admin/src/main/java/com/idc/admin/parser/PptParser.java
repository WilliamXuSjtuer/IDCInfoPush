package com.idc.admin.parser;

import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xslf.usermodel.XSLFTextParagraph;
import org.apache.poi.xslf.usermodel.XSLFTextRun;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class PptParser implements FileParser {

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder content = new StringBuilder();
        try (XMLSlideShow ppt = new XMLSlideShow(inputStream)) {
            int slideNum = 1;
            for (XSLFSlide slide : ppt.getSlides()) {
                content.append("Slide ").append(slideNum++).append(":\n");
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape textShape) {
                        for (XSLFTextParagraph paragraph : textShape.getTextParagraphs()) {
                            for (XSLFTextRun textRun : paragraph.getTextRuns()) {
                                content.append(textRun.getRawText());
                            }
                            content.append("\n");
                        }
                    }
                }
                content.append("\n");
            }
        }
        return content.toString();
    }

    @Override
    public String getSupportedType() {
        return "pptx";
    }
}
