package com.eventify.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Настройки уведомлений пользователя
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Настройки уведомлений пользователя")
public class NotificationPreferences {

    @Schema(
            description = "Получать уведомления когда добавляются новые мероприятия",
            example = "true"
    )
    @Builder.Default
    private Boolean notifyNewEvents = true;

    @Schema(
            description = "Получать напоминания о мероприятиях, забронированных пользователем",
            example = "true"
    )
    @Builder.Default
    private Boolean notifyUpcoming = true;

    @Schema(
            description = "Количество часов до начала мероприятия, за которое будет отправлено уведомление",
            example = "24",
            minimum = "1",
            maximum = "24"
    )
    @Min(value = 1, message = "Notify before hours must be at least 1")
    @Max(value = 24, message = "Notify before hours cannot exceed 24")
    @Builder.Default
    private Integer notifyBeforeHours = 24;
}
