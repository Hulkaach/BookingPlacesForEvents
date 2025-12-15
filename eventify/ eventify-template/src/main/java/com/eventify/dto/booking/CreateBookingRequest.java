package com.eventify.dto.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Запрос на создание бронирования
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание бронирования")
public class CreateBookingRequest {
    @NotNull(message = "Event Id is required")
    @Schema(
            description = "Идентификатор мероприятия",
            example = "123",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long eventId;

    @NotNull(message = "Ticket count is required")
    @Min(value = 1, message = "Ticket count must be at least 1")
    @Schema(
            description = "Количество билетов",
            example = "2",
            maximum = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer ticketCount;
}
