package com.eventify.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Запрос на авторизацию пользователя
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на авторизацию пользователя")
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Schema(
            description = "Электронная почта пользователя",
            example = "user@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(
            description = "Пароль",
            example = "Password123",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String password;
}
