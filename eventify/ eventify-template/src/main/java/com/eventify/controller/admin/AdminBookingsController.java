package com.eventify.controller.admin;

import com.eventify.dto.booking.BookingResponse;
import com.eventify.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/bookings")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Административные функции")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBookingsController {
    private final BookingService bookingService;

    @GetMapping
    @Operation(
            summary = "Получить все бронирования (Admin)",
            description = "Возвращает страницу с бронированиями с фильтрацией"
    )
    public ResponseEntity<Page<BookingResponse>> getAllBookings(
            @Parameter(description = "Идентификатор мероприятия")
            @RequestParam(required = false) Long eventId,

            @Parameter(description = "Только неподтвержденные")
            @RequestParam(required = false) Boolean unconfirmedOnly,

            @Parameter(description = "Параметры пагинации и сортировки")
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<BookingResponse> bookings = bookingService.getAllBookings(eventId, unconfirmedOnly, pageable);
        return ResponseEntity.ok(bookings);
    }

    @PutMapping("/{id}/confirm")
    @Operation(
            summary = "Подтвердить бронирование (Admin)",
            description = "Подтверждает бронирование по ID"
    )
    public ResponseEntity<Void> confirmBooking(
            @Parameter(description = "Идентификатор бронирования", required = true)
            @PathVariable Long id) {

        bookingService.confirmBooking(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить бронирование (Admin)",
            description = "Удаляет бронирование по ID"
    )
    public ResponseEntity<Void> deleteBooking(
            @Parameter(description = "Идентификатор бронирования", required = true)
            @PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }
}
