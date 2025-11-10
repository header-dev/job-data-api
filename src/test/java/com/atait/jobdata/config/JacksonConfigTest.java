package com.atait.jobdata.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

@DisplayName("JacksonConfig Tests")
class JacksonConfigTest {

    @Test
    @DisplayName("Should create ObjectMapper with correct configuration")
    void shouldCreateObjectMapperWithCorrectConfiguration() {
        // Given
        JacksonConfig config = new JacksonConfig();

        // When
        ObjectMapper mapper = config.objectMapper();

        // Then
        assertThat(mapper).isNotNull();
        assertThat(mapper.isEnabled(JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS)).isTrue();
        assertThat(mapper.isEnabled(JsonParser.Feature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER)).isTrue();
        assertThat(mapper.isEnabled(JsonParser.Feature.ALLOW_COMMENTS)).isTrue();
    }

    @Test
    @DisplayName("Should handle JSON with control characters")
    void shouldHandleJsonWithControlCharacters() {
        // Given
        JacksonConfig config = new JacksonConfig();
        ObjectMapper mapper = config.objectMapper();

        // JSON with newline in string (simulated as escaped in Java string)
        String jsonWithControlChar = "{\"name\":\"John\\nDoe\",\"age\":30}";

        // When & Then
        assertThatNoException().isThrownBy(() -> {
            mapper.readTree(jsonWithControlChar);
        });
    }

    @Test
    @DisplayName("Should handle JSON with comments")
    void shouldHandleJsonWithComments() {
        // Given
        JacksonConfig config = new JacksonConfig();
        ObjectMapper mapper = config.objectMapper();

        String jsonWithComments = "{\n" +
                "  // This is a comment\n" +
                "  \"name\": \"John\",\n" +
                "  /* This is another comment */\n" +
                "  \"age\": 30\n" +
                "}";

        // When & Then
        assertThatNoException().isThrownBy(() -> {
            mapper.readTree(jsonWithComments);
        });
    }
}