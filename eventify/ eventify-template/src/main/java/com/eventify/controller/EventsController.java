package com.eventify.controller;

import com.eventify.dto.common.Pageable;
import com.eventify.dto.common.PageableObject;
import com.eventify.dto.common.SortObject;
import com.eventify.dto.event.EventResponse;
import com.eventify.dto.event.PageableEventResponse;
import com.eventify.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Управление мероприятиями")
public class EventsController {

    private final EventService eventService;

    @GetMapping
    @Operation(
            summary = "Получить список мероприятий",
            description = "Возвращает список мероприятий с пагинацией и фильтрацией по датам"
    )
    public ResponseEntity<PageableEventResponse> getEvents(
            @Parameter(description = "Фильтр от даты", example = "2025-01-13T10:00:00")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @Parameter(description = "Фильтр до даты", example = "2025-01-23T10:00:00")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,

            @Parameter(description = "Параметры пагинации и сортировки")
            @ModelAttribute
            Pageable pageable) {

        PageRequest pageRequest = PageRequest.of(
                pageable.getPage(),
                pageable.getSize(),
                getSort(pageable.getSort())
        );

        Page<EventResponse> page = eventService.getEvents(from, to, pageRequest);

        PageableEventResponse response = buildPageableEventResponse(page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить мероприятие по ID",
            description = "Возвращает детальную информацию о мероприятии"
    )
    public ResponseEntity<EventResponse> getEvent(
            @Parameter(description = "Идентификатор мероприятия", required = true, example = "1")
            @PathVariable Long id) {
        EventResponse event = eventService.getEvent(id);
        return ResponseEntity.ok(event);
    }

    private Sort getSort(List<String> sortList) {
        if (sortList == null || sortList.isEmpty()) {
            return Sort.unsorted();
        }

        List<Sort.Order> orders = sortList.stream()
                .map(sortParam -> {
                    String[] parts = sortParam.split(",");
                    String property = parts[0].trim();
                    Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                            ? Sort.Direction.DESC
                            : Sort.Direction.ASC;
                    return new Sort.Order(direction, property);
                })
                .collect(Collectors.toList());

        return Sort.by(orders);
    }

    private PageableEventResponse buildPageableEventResponse(Page<EventResponse> page) {
        SortObject sortObject = new SortObject();
        Sort sort = page.getSort();
        sortObject.setEmpty(sort.isEmpty());
        sortObject.setSorted(sort.isSorted());
        sortObject.setUnsorted(sort.isUnsorted());

        PageableObject pageableObject = new PageableObject();
        pageableObject.setOffset(page.getPageable().getOffset());
        pageableObject.setSort(sortObject);
        pageableObject.setPaged(page.getPageable().isPaged());
        pageableObject.setPageNumber(page.getPageable().getPageNumber());
        pageableObject.setPageSize(page.getPageable().getPageSize());
        pageableObject.setUnpaged(page.getPageable().isUnpaged());

        return PageableEventResponse.builder()
                .content(page.getContent())
                .pageable(pageableObject)
                .last(page.isLast())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .number(page.getNumber())
                .sort(sortObject)
                .first(page.isFirst())
                .numberOfElements(page.getNumberOfElements())
                .empty(page.isEmpty())
                .build();
    }
}
