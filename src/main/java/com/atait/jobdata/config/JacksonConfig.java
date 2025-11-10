package com.atait.jobdata.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for JSON processing
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Allow unquoted control characters in JSON
        mapper.configure(
                com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS,
                true
        );

        // Allow backslash escaping
        mapper.configure(
                com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER,
                true
        );

        // Allow comments in JSON
        mapper.configure(
                com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_COMMENTS,
                true
        );

        return mapper;
    }
}