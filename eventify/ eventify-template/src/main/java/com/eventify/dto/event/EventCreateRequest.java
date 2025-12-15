package com.eventify.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Запрос на создание мероприятия
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание мероприятия")
public class EventCreateRequest {
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
    @Schema(
            description = "Название мероприятия",
            example = "Выставка восковых фигур",
            minLength = 1,
            maxLength = 100,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String title;

    @Schema(
            description = "Описание мероприятия",
            example = "Выставка восковых фигур знаменитостей 21 века"
    )
    private String description;

    @Schema(
            description = "URL обложки мероприятия",
            example = "https://example.com/image.jpg"
    )
    private String coverUrl;

    @NotNull(message = "Date and time is required")
    @Schema(
            description = "Дата и время мероприятия",
            example = "2024-12-31T20:00:00",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDateTime dateTime;

    @NotNull(message = "Total tickets is required")
    @Min(value = 1, message = "Total tickets must be at least 1")
    @Schema(
            description = "Общее число мест на мероприятие",
            example = "100",
            minimum = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer totalTickets;
}
