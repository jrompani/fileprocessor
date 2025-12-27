package com.kinetic.filesprocessorkinetic.domain.enums;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileTypeTest {

    @Test
    void testEnumValues() {
        // When
        FileType[] types = FileType.values();

        // Then
        assertThat(types).hasSize(1);
        assertThat(types).containsExactly(FileType.TXT);
    }

    @Test
    void testValueOf() {
        // When & Then
        assertThat(FileType.valueOf("TXT")).isEqualTo(FileType.TXT);
    }

    @Test
    void testEnumToString() {
        // Then
        assertThat(FileType.TXT.toString()).isEqualTo("TXT");
    }

    @Test
    void testCaseInsensitiveDeserialization() throws Exception {
        // Given
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(com.fasterxml.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);

        // When & Then - Test uppercase
        String jsonUpper = "\"TXT\"";
        FileType resultUpper = mapper.readValue(jsonUpper, FileType.class);
        assertThat(resultUpper).isEqualTo(FileType.TXT);

        // When & Then - Test lowercase
        String jsonLower = "\"txt\"";
        FileType resultLower = mapper.readValue(jsonLower, FileType.class);
        assertThat(resultLower).isEqualTo(FileType.TXT);

        // When & Then - Test mixed case
        String jsonMixed = "\"Txt\"";
        FileType resultMixed = mapper.readValue(jsonMixed, FileType.class);
        assertThat(resultMixed).isEqualTo(FileType.TXT);
    }

    @Test
    void testSerialization() throws Exception {
        // Given
        ObjectMapper mapper = new ObjectMapper();

        // When
        String json = mapper.writeValueAsString(FileType.TXT);

        // Then
        assertThat(json).isEqualTo("\"TXT\"");
    }
}
