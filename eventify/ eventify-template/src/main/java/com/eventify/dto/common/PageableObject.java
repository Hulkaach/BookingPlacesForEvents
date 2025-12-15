package com.eventify.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageableObject {
    private Long offset;
    private SortObject sort;
    private Boolean paged;
    private Integer pageNumber;
    private Integer pageSize;
    private Boolean unpaged;
}
