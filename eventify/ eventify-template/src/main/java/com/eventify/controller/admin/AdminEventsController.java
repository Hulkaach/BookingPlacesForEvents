package com.eventify.controller.admin;

import com.eventify.dto.event.EventCreateRequest;
import com.eventify.dto.event.EventResponse;
import com.eventify.dto.event.EventUpdateRequest;
import com.eventify.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для административных операций с мероприятиями
 * Доступен только пользователям с ролью ADMIN
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/events")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Административные функции")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEventsController {

    private final EventService eventService;

    @PostMapping
    @Operation(
            summary = "Создать мероприятие (Admin)",
            description = "Создание нового мероприятия. Доступно только администраторам."
    )
    public ResponseEntity<EventResponse> createEvent(
            @Parameter(description = "Данные для создания мероприятия", required = true)
            @Valid @RequestBody EventCreateRequest request) {

        log.info("Admin creating event: title={}", request.getTitle());

        EventResponse createdEvent = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить мероприятие (Admin)",
            description = "Обновление существующего мероприятия. Доступно только администраторам."
    )
    public ResponseEntity<EventResponse> updateEvent(
            @Parameter(description = "ID мероприятия", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(description = "Данные для обновления мероприятия", required = true)
            @Valid @RequestBody EventUpdateRequest request) {

        log.info("Admin updating event id={}", id);
        EventResponse updatedEvent = eventService.updateEvent(id, request);
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить мероприятие (Admin)",
            description = "Удаление мероприятия. Доступно только администраторам."
    )
    public ResponseEntity<Void> deleteEvent(
            @Parameter(description = "ID мероприятия", required = true, example = "1")
            @PathVariable Long id) {

        log.info("Admin deleting event id={}", id);
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }
}
