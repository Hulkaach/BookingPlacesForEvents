package com.eventify.repository;

import com.eventify.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);

    List<Booking> findByEventId(Long eventId);

    List<Booking> findByConfirmedFalseAndExpiryTimeBefore(LocalDateTime now);

    @Query("SELECT b FROM Booking b WHERE " +
            "(:eventId IS NULL OR b.event.id = :eventId) AND " +
            "(:unconfirmedOnly IS NULL OR :unconfirmedOnly = false OR b.confirmed = false)")
    Page<Booking> findAllWithFilters(
            @Param("eventId") Long eventId,
            @Param("unconfirmedOnly") Boolean unconfirmedOnly,
            Pageable pageable
    );

    @Query("SELECT b FROM Booking b WHERE " +
            "(:eventId IS NULL OR b.event.id = :eventId) AND " +
            "(:unconfirmedOnly IS NULL OR :unconfirmedOnly = false OR b.confirmed = false)")
    List<Booking> findAllWithFilters(
            @Param("eventId") Long eventId,
            @Param("unconfirmedOnly") Boolean unconfirmedOnly
    );
}
