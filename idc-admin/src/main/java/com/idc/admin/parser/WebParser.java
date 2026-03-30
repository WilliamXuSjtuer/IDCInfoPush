package com.idc.admin.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.net.URL;

@Component
public class WebParser implements FileParser {

    @Override
    public String parse(InputStream inputStream) throws Exception {
        Document doc = Jsoup.parse(inputStream, "UTF-8", "");
        StringBuilder content = new StringBuilder();
        content.append("Title: ").append(doc.title()).append("\n\n");
        Elements paragraphs = doc.select("p, div, article, section");
        for (Element p : paragraphs) {
            String text = p.text().trim();
            if (!text.isEmpty()) {
                content.append(text).append("\n");
            }
        }
        return content.toString();
    }

    public String parseUrl(String url) throws Exception {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get();
        StringBuilder content = new StringBuilder();
        content.append("Title: ").append(doc.title()).append("\n\n");
        Elements paragraphs = doc.select("p, div, article, section");
        for (Element p : paragraphs) {
            String text = p.text().trim();
            if (!text.isEmpty()) {
                content.append(text).append("\n");
            }
        }
        return content.toString();
    }

    @Override
    public String getSupportedType() {
        return "html";
    }
}
