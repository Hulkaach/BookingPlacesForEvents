package com.eventify.service;

import com.eventify.dto.event.EventCreateRequest;
import com.eventify.dto.event.EventResponse;
import com.eventify.dto.event.EventUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface EventService {
    Page<EventResponse> getEvents(LocalDateTime from, LocalDateTime to, Pageable pageable);

    EventResponse getEvent(Long id);

    EventResponse createEvent(EventCreateRequest request);

    EventResponse updateEvent(Long id, EventUpdateRequest request);

    void deleteEvent(Long id);
}
