package com.hotel.booking.service;

import com.hotel.booking.client.HotelServiceClient;
import com.hotel.booking.dto.RoomAvailabilityRequest;
import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.dto.RoomReleaseRequest;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.UserRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HotelServiceClient hotelServiceClient;

    public BookingService(BookingRepository bookingRepository,
                          UserRepository userRepository,
                          HotelServiceClient hotelServiceClient) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.hotelServiceClient = hotelServiceClient;
    }

    @Transactional
    public Booking createBooking(Long roomId, LocalDate startDate, LocalDate endDate,
                                 Long userId, boolean autoSelect) {
        validateDates(startDate, endDate);

        String sagaId = UUID.randomUUID().toString();
        Long selectedRoomId = roomId;

        try {
            if (!autoSelect && isRoomAlreadyBooked(selectedRoomId, startDate, endDate)) {
                throw new RoomAlreadyBookedException("Room already booked for selected dates");
            }

            Optional<Booking> existing = bookingRepository.findByCorrelationId(sagaId);
            if (existing.isPresent()) {
                log.info("Request already processed with correlationId: {}", sagaId);
                return existing.get();
            }

            if (autoSelect) {
                selectedRoomId = autoSelectRoom(startDate, endDate);
                if (selectedRoomId == null) {
                    throw new RuntimeException("No available rooms found for auto-select");
                }
                log.info("Auto-selected room: {} for user: {}", selectedRoomId, userId);
            }

            if (autoSelect && isRoomAlreadyBooked(selectedRoomId, startDate, endDate)) {
                throw new RoomAlreadyBookedException("Auto-selected room already booked");
            }

            Booking booking = createPendingBooking(selectedRoomId, userId, startDate, endDate, sagaId);

            boolean locked = confirmAvailabilityWithRetry(selectedRoomId, startDate, endDate, sagaId);
            if (!locked) {
                throw new RuntimeException("Room not available after retries");
            }

            booking.setStatus(Booking.Status.CONFIRMED);
            booking = bookingRepository.save(booking);

            log.info("Booking {} confirmed successfully for room: {}", booking.getId(), selectedRoomId);
            return booking;

        } catch (RoomAlreadyBookedException e) {
            log.warn("Room already booked: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            log.error("Saga {} failed: {}", sagaId, e.getMessage());
            compensate(sagaId, selectedRoomId);
            throw new RuntimeException("Booking failed: " + e.getMessage(), e);
        }
    }

    // АВТОПОДБОР КОМНАТЫ
    private Long autoSelectRoom(LocalDate startDate, LocalDate endDate) {
        try {
            List<RoomDTO> recommendedRooms = hotelServiceClient.getRecommendedRooms(startDate, endDate);
            if (recommendedRooms == null || recommendedRooms.isEmpty()) {
                return null;
            }
            return recommendedRooms.get(0).getId();
        } catch (FeignException e) {
            log.error("Failed to get recommended rooms: {}", e.getMessage());
            throw new RuntimeException("Hotel service unavailable for auto-select");
        }
    }

    @Retryable(
            value = {FeignException.class, RuntimeException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    private boolean confirmAvailabilityWithRetry(Long roomId, LocalDate startDate,
                                                 LocalDate endDate, String correlationId) {
        RoomAvailabilityRequest request = new RoomAvailabilityRequest();
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setCorrelationId(correlationId);

        log.info("Attempting to confirm availability for room: {} with correlation: {}", roomId, correlationId);
        return hotelServiceClient.confirmAvailability(roomId, request);
    }

    private Booking createPendingBooking(Long roomId, Long userId, LocalDate startDate,
                                         LocalDate endDate, String sagaId) {
        Booking booking = new Booking();
        booking.setRoomId(roomId);
        booking.setUserId(userId);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setStatus(Booking.Status.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setCorrelationId(sagaId);
        return bookingRepository.save(booking);
    }

    private void compensate(String sagaId, Long roomId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByCorrelationId(sagaId);
            if (bookingOpt.isPresent()) {
                Booking booking = bookingOpt.get();
                booking.setStatus(Booking.Status.CANCELLED);
                bookingRepository.save(booking);
                log.info("Booking cancelled in compensation: {}", sagaId);
            }

            RoomReleaseRequest releaseRequest = new RoomReleaseRequest();
            releaseRequest.setCorrelationId(sagaId);
            hotelServiceClient.releaseRoom(roomId, releaseRequest);
            log.info("Room released in compensation: {} for room: {}", sagaId, roomId);
        } catch (Exception e) {
            log.error("Compensation failed for saga {}: {}", sagaId, e.getMessage());
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new RuntimeException("Start and end dates are required");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("Start date cannot be in the past");
        }
        if (endDate.isBefore(startDate)) {
            throw new RuntimeException("End date must be after start date");
        }
        if (startDate.isAfter(endDate.plusDays(30))) {
            throw new RuntimeException("Booking cannot exceed 30 days");
        }
    }

    private boolean isRoomAlreadyBooked(Long roomId, LocalDate startDate, LocalDate endDate) {
        List<Booking> existing = bookingRepository.findAll().stream()
                .filter(b -> b.getRoomId().equals(roomId))
                .filter(b -> b.getStatus() == Booking.Status.CONFIRMED)
                .filter(b -> datesOverlap(b.getStartDate(), b.getEndDate(), startDate, endDate))
                .collect(Collectors.toList());
        return !existing.isEmpty();
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1);
    }

    static class RoomAlreadyBookedException extends RuntimeException {
        public RoomAlreadyBookedException(String message) {
            super(message);
        }
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = getBookingById(bookingId);
        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("You can only cancel your own bookings");
        }
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new RuntimeException("Booking already cancelled");
        }
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        RoomReleaseRequest releaseRequest = new RoomReleaseRequest();
        releaseRequest.setCorrelationId(booking.getCorrelationId());
        try {
            hotelServiceClient.releaseRoom(booking.getRoomId(), releaseRequest);
        } catch (Exception e) {
            log.error("Failed to release room during cancellation: {}", e.getMessage());
        }
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsByStatus(Booking.Status status) {
        return bookingRepository.findByStatus(status);
    }
}