package com.eventify.dto.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Сведения о мероприятии
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Сведения о мероприятии")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventResponse {

    @Schema(
            description = "Идентификатор мероприятия",
            example = "12"
    )
    private Long id;

    @Schema(
            description = "Название мероприятия",
            example = "Выставка восковых фигур"
    )
    private String title;

    @Schema(
            description = "Описание мероприятия",
            example = "Выставка восковых фигур знаменитостей 21 века"
    )
    private String description;

    @Schema(
            description = "Дата и время начала мероприятия",
            example = "2025-01-13T09:00:00"
    )
    private LocalDateTime dateTime;

    @Schema(
            description = "Общее число мест на мероприятие",
            example = "150"
    )
    private Integer totalTickets;

    @Schema(
            description = "Число мест, доступных к бронированию",
            example = "30"
    )
    private Integer availableTickets;

    @Schema(
            description = "URL обложки мероприятия",
            example = "https://example.com/image.jpg"
    )
    private String coverUrl;
}
