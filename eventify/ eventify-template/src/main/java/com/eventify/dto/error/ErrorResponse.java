package com.eventify.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Сообщение о произошедшей ошибке
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Сообщение о произошедшей ошибке")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    @Schema(
            description = "Машинно-читаемый код ошибки",
            example = "VALIDATION_FAILED",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String code;

    @Schema(
            description = "Уровень серьезности",
            example = "error",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LevelEnum level;

    @Schema(
            description = "Человеко-читаемое сообщение",
            example = "Некоторые поля заполнены неверно",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String message;

    @Schema(
            description = "Детали ошибки"
    )
    private List<ErrorDetail> details;

    /**
     * Уровень серьезности ошибки
     */
    public enum LevelEnum {
        @Schema(description = "Информационное сообщение", example = "info")
        INFO("info"),

        @Schema(description = "Предупреждение", example = "warning")
        WARNING("warning"),

        @Schema(description = "Ошибка", example = "error")
        ERROR("error");

        private final String value;

        LevelEnum(String value) {
            this.value = value;
        }

        @JsonValue
        public String getValue() {
            return value;
        }

        public static LevelEnum fromValue(String value) {
            for (LevelEnum level : LevelEnum.values()) {
                if (level.value.equalsIgnoreCase(value)) {
                    return level;
                }
            }
            throw new IllegalArgumentException("Unknown level: " + value);
        }
    }
}
