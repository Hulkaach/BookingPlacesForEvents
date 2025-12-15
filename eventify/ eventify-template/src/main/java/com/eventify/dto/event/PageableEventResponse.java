package com.eventify.dto.event;

import com.eventify.dto.common.PageableObject;
import com.eventify.dto.common.SortObject;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Страница с мероприятиями
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Страница с мероприятиями")
public class PageableEventResponse {
    @Schema(description = "Содержимое страницы")
    private List<EventResponse> content;

    @JsonProperty("pageable")
    @Schema(description = "Информация о пагинации")
    private PageableObject pageable;

    @Schema(description = "Последняя ли это страница")
    private Boolean last;

    @Schema(description = "Общее количество элементов")
    private Long totalElements;

    @Schema(description = "Общее количество страниц")
    private Integer totalPages;

    @Schema(description = "Размер страницы")
    private Integer size;

    @Schema(description = "Номер текущей страницы")
    private Integer number;

    @Schema(description = "Информация о сортировке")
    private SortObject sort;

    @Schema(description = "Первая ли это страница")
    private Boolean first;

    @Schema(description = "Количество элементов на текущей странице")
    private Integer numberOfElements;

    @Schema(description = "Пуста ли страница")
    private Boolean empty;
}
