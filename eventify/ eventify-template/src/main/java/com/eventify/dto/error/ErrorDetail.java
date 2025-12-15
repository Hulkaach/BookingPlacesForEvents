package com.eventify.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Сведения о произошедшей ошибке
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Сведения о произошедшей ошибке")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDetail {
    @Schema(
            description = "Поле, которое содержит ошибку",
            example = "email",
            nullable = true
    )
    private String field;

    @Schema(
            description = "Описание ошибки",
            example = "Должен быть валидным email адресом",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String message;
}
