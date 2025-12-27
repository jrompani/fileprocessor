package com.kinetic.filesprocessorkinetic.domain.enums;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * File types supported by the processor.
 * 
 * <p>This enum uses {@link JsonFormat.Feature#ACCEPT_CASE_INSENSITIVE_PROPERTIES}
 * to allow case-insensitive deserialization from JSON.
 * 
 * <p>Examples of valid JSON values:
 * <ul>
 *   <li>"TXT" (uppercase)</li>
 *   <li>"txt" (lowercase)</li>
 *   <li>"Txt" (mixed case)</li>
 * </ul>
 */
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public enum FileType {
    TXT
}
