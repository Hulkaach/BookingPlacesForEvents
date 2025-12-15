package com.eventify.repository;

import com.eventify.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {
    List<Event> findByDateTimeBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.event.id = :eventId AND b.confirmed = true")
    long countConfirmedBookings(@Param("eventId") Long eventId);

    List<Event> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT e FROM Event e WHERE e.availableTickets > 0 AND e.dateTime > CURRENT_TIMESTAMP")
    List<Event> findAvailableFutureEvents();
}
