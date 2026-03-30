package com.idc.admin.parser;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class PdfParser implements FileParser {

    @Override
    public String parse(InputStream inputStream) throws Exception {
        PDDocument document = Loader.loadPDF(inputStream.readAllBytes());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    @Override
    public String getSupportedType() {
        return "pdf";
    }
}
