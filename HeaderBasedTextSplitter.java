package com.example.crmchunking.splitter;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HeaderBasedTextSplitter implements DocumentTransformer {
    private final List<String> headers;

    public HeaderBasedTextSplitter(List<String> headers) {
        this.headers = headers != null ? headers : List.of("#", "##", "###");
    }

    @Override
    public List<Document> apply(List<Document> documents) {
        List<Document> splitDocuments = new ArrayList<>();
        for (Document doc : documents) {
            splitDocuments.addAll(splitByHeader(doc));
        }
        return splitDocuments;
    }

    private List<Document> splitByHeader(Document doc) {
        String content = doc.getContent();
        List<Document> chunks = new ArrayList<>();
        
        StringBuilder headerRegex = new StringBuilder("^(");
        for (int i = 0; i < headers.size(); i++) {
            headerRegex.append(Pattern.quote(headers.get(i)));
            if (i < headers.size() - 1) {
                headerRegex.append("|");
            }
        }
        headerRegex.append(")\\s+(.+)$");
        Pattern pattern = Pattern.compile(headerRegex.toString(), Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(content);
        
        int lastIndex = 0;
        String currentHeader = "Root";
        
        while (matcher.find()) {
            int matchStart = matcher.start();
            if (matchStart > lastIndex) {
                String segment = content.substring(lastIndex, matchStart).trim();
                if (!segment.isEmpty()) {
                    Document chunk = new Document(segment, new java.util.HashMap<>(doc.getMetadata()));
                    chunk.getMetadata().put("section_header", currentHeader);
                    chunks.add(chunk);
                }
            }
            currentHeader = matcher.group(0).trim();
            lastIndex = matchStart;
        }
        
        if (lastIndex < content.length()) {
            String segment = content.substring(lastIndex).trim();
            if (!segment.isEmpty()) {
                Document chunk = new Document(segment, new java.util.HashMap<>(doc.getMetadata()));
                chunk.getMetadata().put("section_header", currentHeader);
                chunks.add(chunk);
            }
        }
        
        return chunks;
    }
}