package com.example.crmchunking.config;

import com.example.crmchunking.splitter.HeaderBasedTextSplitter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class TextSplitterConfig {
    private static final Logger log = LoggerFactory.getLogger(TextSplitterConfig.class);

    @Bean
    public TokenTextSplitter tokenTextSplitter() {
        log.info("Configuring TokenTextSplitter bean... (Optimized for process steps preservation)");
        int defaultChunkSize = 350;
        int minChunkSizeChars = 100;
        int minChunkLengthToSplit = 50;
        int overlap = 80;
        boolean keepDelimiter = true;

        return new TokenTextSplitter(
                defaultChunkSize,
                minChunkSizeChars,
                minChunkLengthToSplit,
                overlap,
                keepDelimiter
        );
    }

    @Bean
    public HeaderBasedTextSplitter headerBasedTextSplitter() {
        log.info("Configuring HeaderBasedTextSplitter bean... (Optimized for structured loyalty program documents)");
        return new HeaderBasedTextSplitter(List.of("#", "##", "###"));
    }
}