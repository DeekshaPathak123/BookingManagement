package com.example.booking.service;

import com.example.booking.dto.CreateBookingRequest;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Session;
import com.example.booking.exception.BookingConflictException;
import com.example.booking.exception.ResourceNotFoundException;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.SessionRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;

    public BookingService(
            BookingRepository bookingRepository,
            SessionRepository sessionRepository) {

        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public Booking createBooking(CreateBookingRequest request) {
        
        // Check if offering exists
        List<Session> newOfferingSessions = sessionRepository.findByOfferingId(request.getOfferingId());
        if (newOfferingSessions.isEmpty()) {
            throw new ResourceNotFoundException("Offering not found or has no sessions");
        }

        // Check if already booked
        List<Booking> existingBooking = bookingRepository.findByParentId(request.getParentId());
        for (Booking booking : existingBooking) {
            if (booking.getOfferingId().equals(request.getOfferingId())) {
                throw new BookingConflictException("Already booked this offering");
            }
        }

        // Use pessimistic locking to prevent concurrent booking conflicts
        List<Booking> existingBookings = bookingRepository.findByParentIdWithLock(request.getParentId());

        List<Session> bookedSessions = new ArrayList<>();

        for (Booking booking : existingBookings) {
            bookedSessions.addAll(
                    sessionRepository.findByOfferingId(
                            booking.getOfferingId())
            );
        }

        for (Session newSession : newOfferingSessions) {
            for (Session bookedSession : bookedSessions) {
                if (isOverlapping(newSession, bookedSession)) {
                    throw new BookingConflictException(
                            "Session timing conflict detected");
                }
            }
        }

        Booking booking = new Booking();
        booking.setParentId(request.getParentId());
        booking.setOfferingId(request.getOfferingId());
        booking.setBookedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    private boolean isOverlapping(Session first, Session second) {
        return first.getStartTime().isBefore(second.getEndTime())
                &&
                first.getEndTime().isAfter(second.getStartTime());
    }

    public List<Booking> getBookings(Long parentId) {
        return bookingRepository.findByParentId(parentId);
    }
}