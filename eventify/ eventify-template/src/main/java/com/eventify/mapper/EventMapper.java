package com.eventify.mapper;

import com.eventify.dto.event.EventCreateRequest;
import com.eventify.dto.event.EventResponse;
import com.eventify.dto.event.EventUpdateRequest;
import com.eventify.entity.Event;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(source = "dateTime", target = "dateTime")
    @Mapping(source = "totalTickets", target = "totalTickets")
    @Mapping(source = "availableTickets", target = "availableTickets")
    @Mapping(source = "coverUrl", target = "coverUrl")
    EventResponse toDto(Event event);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableTickets", source = "totalTickets")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    Event toEntity(EventCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableTickets", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    void updateEntity(EventUpdateRequest request, @MappingTarget Event event);
}
