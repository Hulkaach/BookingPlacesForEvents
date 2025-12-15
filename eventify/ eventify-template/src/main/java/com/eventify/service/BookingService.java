package com.eventify.service;

import com.eventify.dto.booking.BookingResponse;
import com.eventify.dto.booking.CreateBookingRequest;
import com.eventify.dto.booking.UpdateBookingRequest;
import com.eventify.entity.Booking;
import com.eventify.entity.Event;
import com.eventify.entity.User;
import com.eventify.exception.BusinessException;
import com.eventify.exception.ResourceNotFoundException;
import com.eventify.exception.UnauthorizedException;
import com.eventify.mapper.BookingMapper;
import com.eventify.repository.BookingRepository;
import com.eventify.repository.EventRepository;
import com.eventify.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getAvailableTickets() < request.getTicketCount()) {
            throw new BusinessException("Not enough available tickets");
        }

        if (event.getDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Event has already passed");
        }

        Booking booking = Booking.builder()
                .user(user)
                .event(event)
                .ticketCount(request.getTicketCount())
                .customerEmail(userEmail)
                .confirmed(false)
                .expiryTime(LocalDateTime.now().plusHours(24))
                .timezone("UTC")
                .build();

        event.setAvailableTickets(event.getAvailableTickets() - request.getTicketCount());
        eventRepository.save(event);

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created: id={}, user={}, event={}", savedBooking.getId(), userEmail, event.getId());

        return bookingMapper.toDto(savedBooking);
    }

    public List<BookingResponse> getUserBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Booking> bookings = bookingRepository.findByUserId(user.getId());
        return bookings.stream()
                .map(bookingMapper::toDto)
                .toList();
    }

    public BookingResponse getBookingById(Long id, String userEmail) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomerEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only view your own bookings");
        }

        return bookingMapper.toDto(booking);
    }

    @Transactional
    public BookingResponse updateBooking(Long id, UpdateBookingRequest request, String userEmail) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomerEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only update your own bookings");
        }

        Event event = booking.getEvent();
        int ticketDifference = request.getTicketCount() - booking.getTicketCount();

        if (ticketDifference > 0) {
            if (event.getAvailableTickets() < ticketDifference) {
                throw new BusinessException("Not enough available tickets");
            }
            event.setAvailableTickets(event.getAvailableTickets() - ticketDifference);
        } else if (ticketDifference < 0) {
            event.setAvailableTickets(event.getAvailableTickets() + Math.abs(ticketDifference));
        }

        booking.setTicketCount(request.getTicketCount());
        eventRepository.save(event);
        Booking updateBooking = bookingRepository.save(booking);

        log.info("Booking updated: id={}, newTicketCount={}", id, request.getTicketCount());
        return bookingMapper.toDto(updateBooking);
    }

    @Transactional
    public void cancelBooking(Long id, String userEmail) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomerEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only cancel your own bookings");
        }

        Event event = booking.getEvent();
        event.setAvailableTickets(event.getAvailableTickets() + booking.getTicketCount());

        booking.setConfirmed(false);

        eventRepository.save(event);
        bookingRepository.save(booking);

        log.info("Booking cancelled: id={}, user={}", id, userEmail);
    }

    @Transactional
    public void confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getConfirmed()) {
            throw new BusinessException("Booking is already confirmed");
        }

        if (booking.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Booking has expired");
        }

        booking.setConfirmed(true);
        bookingRepository.save(booking);

        log.info("Booking confirmed: id={}", id);
    }

    public Page<BookingResponse> getAllBookings(Long eventId, Boolean unconfirmedOnly, Pageable pageable) {
        Specification<Booking> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (eventId != null) {
                predicates.add(cb.equal(root.get("event").get("id"), eventId));
            }

            if (Boolean.TRUE.equals(unconfirmedOnly)) {
                predicates.add(cb.isFalse(root.get("confirmed")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Booking> bookings = bookingRepository.findAll(spec, pageable);
        return bookings.map(bookingMapper::toDto);
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Event event = booking.getEvent();
        event.setAvailableTickets(event.getAvailableTickets() + booking.getTicketCount());
        eventRepository.save(event);

        bookingRepository.delete(booking);
        log.info("Admin deleted booking: id={}", id);
    }
}
