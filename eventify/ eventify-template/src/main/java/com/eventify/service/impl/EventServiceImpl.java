package com.eventify.service.impl;

import com.eventify.dto.event.EventCreateRequest;
import com.eventify.dto.event.EventResponse;
import com.eventify.dto.event.EventUpdateRequest;
import com.eventify.entity.Booking;
import com.eventify.entity.Event;
import com.eventify.exception.BusinessException;
import com.eventify.exception.ResourceNotFoundException;
import com.eventify.mapper.EventMapper;
import com.eventify.repository.BookingRepository;
import com.eventify.repository.EventRepository;
import com.eventify.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final EventMapper mapper;

    @Override
    public Page<EventResponse> getEvents(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Specification<Event> spec = Specification.where(null);

        if (from != null) {
            spec = spec.and(((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dateTime"), from)));
        }

        if (to != null) {
            spec = spec.and(((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dateTime"), to)));
        }

        spec = spec.and(((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dateTime"), LocalDateTime.now())));

        Page<Event> eventsPage = eventRepository.findAll(spec, pageable);

        return eventsPage.map(mapper::toDto);
    }

    @Override
    public EventResponse getEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return mapper.toDto(event);
    }

    @Override
    @Transactional
    public EventResponse createEvent(EventCreateRequest request) {
        List<Event> conflictingEvents = eventRepository.findByDateTimeBetween(
                request.getDateTime().minusHours(2),
                request.getDateTime().plusHours(2)
        );

        if (!conflictingEvents.isEmpty()) {
            throw new BusinessException("Event time conflicts with existing events");
        }

        Event event = mapper.toEntity(request);
        event.setAvailableTickets(request.getTotalTickets());

        Event savedEvent = eventRepository.save(event);
        log.info("Event created: id={}, title={}", savedEvent.getId(), savedEvent.getTitle());

        return mapper.toDto(savedEvent);
    }

    @Override
    @Transactional
    public EventResponse updateEvent(Long id, EventUpdateRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (request.getDateTime() != null && !request.getDateTime().equals(event.getDateTime())) {
            List<Booking> existingBookings = bookingRepository.findByEventId(id);
            if (!existingBookings.isEmpty()) {
                throw new BusinessException("Cannot change event date because there are existing bookings");
            }

            List<Event> conflictingEvents = eventRepository.findByDateTimeBetween(
                    request.getDateTime().minusHours(2),
                    request.getDateTime().plusHours(2)
            );
            conflictingEvents.removeIf(e -> e.getId().equals(id));

            if (!conflictingEvents.isEmpty()) {
                throw new BusinessException("Event time conflicts with existing events");
            }
        }

        Integer oldTotalTickets = event.getTotalTickets();

        mapper.updateEntity(request, event);

        if (request.getTotalTickets() != null && !request.getTotalTickets().equals(oldTotalTickets)) {
            int difference = request.getTotalTickets() - oldTotalTickets;
            int newAvailableTicket = Math.max(0, event.getAvailableTickets() + difference);

            if (newAvailableTicket > request.getTotalTickets()) {
                newAvailableTicket = request.getTotalTickets();
            }
            event.setTotalTickets(newAvailableTicket);
        }

        Event updateEvent = eventRepository.save(event);
        log.info("Event updated: id={}", id);

        return mapper.toDto(updateEvent);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        List<Booking> bookings = bookingRepository.findByEventId(id);
        if (!bookings.isEmpty()) {
            boolean hasConfirmedBookings = bookings.stream()
                    .anyMatch(Booking::getConfirmed);

            if (hasConfirmedBookings) {
                throw new BusinessException("Cannot delete event with confirmed bookings");
            }
            throw new BusinessException("Event has pending bookings. Cancel them first or contact support.");
        }

        eventRepository.delete(event);
        log.info("Event deleted: id={}, title={}", id, event.getTitle());
    }
}
