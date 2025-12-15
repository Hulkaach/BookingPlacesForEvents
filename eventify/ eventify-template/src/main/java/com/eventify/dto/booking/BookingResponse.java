package com.eventify.dto.booking;

import com.eventify.dto.event.EventResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Бронирование
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Бронирование")
public class BookingResponse {
    @Schema(
            description = "Идентификатор бронирования",
            example = "123",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long id;

    @Schema(
            description = "Мероприятие",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private EventResponse event;

    @Schema(
            description = "Электронная почта пользователя",
            example = "user@mail.com"
    )
    private String customerEmail;

    @Schema(
            description = "Количество билетов",
            example = "2"
    )
    private Integer ticketCount;

    @Schema(
            description = "Дата создания бронирования",
            example = "2025-01-01T10:10:00"
    )
    private LocalDateTime createdAt;

    @Schema(
            description = "Дата, до которой бронирование должно быть подтверждено",
            example = "2025-01-01T11:10:00"
    )
    private LocalDateTime expiryTime;

    @Schema(
            description = "Признак подтвержденного броонирования",
            example = "false"
    )
    private Boolean confirmed;

    @Schema(
            description = "Таймзона",
            example = "UTC"
    )
    private String timezone;
}
