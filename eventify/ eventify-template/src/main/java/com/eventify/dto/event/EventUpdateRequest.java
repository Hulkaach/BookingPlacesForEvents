package com.eventify.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Запрос на изменение сведений о мероприятии
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на изменение сведений о мероприятии")
public class EventUpdateRequest {
    @Size(min = 0, max = 100, message = "Title must be between 0 and 100 characters")
    @Schema(
            description = "Название мероприятия",
            example = "Обновленное название концерта",
            minLength = 0,
            maxLength = 100
    )
    private String title;

    @Schema(
            description = "Описание мероприятия",
            example = "Обновленное описание мероприятия"
    )
    private String description;

    @Schema(
            description = "Дата и время начала мероприятия",
            example = "2025-01-13T11:00:00"
    )
    private LocalDateTime dateTime;

    @Min(value = 1, message = "Total tickets must be at least 1")
    @Schema(
            description = "Общее число мест на мероприятие",
            example = "150",
            minimum = "1"
    )
    private Integer totalTickets;

    @Schema(
            description = "URL обложки",
            example = "https://example.com/new-image.jpg"
    )
    private String coverUrl;
}
