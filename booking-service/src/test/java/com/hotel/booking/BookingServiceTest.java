package com.hotel.booking;

import com.hotel.booking.entity.Booking;
import com.hotel.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void testGetAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        assertNotNull(bookings);
    }

    @Test
    void testGetBookingsByStatus() {
        List<Booking> pendingBookings = bookingService.getBookingsByStatus(Booking.Status.PENDING);
        assertNotNull(pendingBookings);
    }

    @Test
    void testGetUserBookings() {
        List<Booking> userBookings = bookingService.getUserBookings(1L);
        assertNotNull(userBookings);
    }

    @Test
    void testGetBookingById() {
        try {
            Booking booking = bookingService.getBookingById(1L);
            assertNotNull(booking);
        } catch (Exception e) {
            // Если нет бронирования с ID=1
            assertTrue(e.getMessage().contains("not found"));
        }
    }

    @Test
    void testDateValidation_ThroughCreateBooking() {
        LocalDate pastDate = LocalDate.now().minusDays(1);
        LocalDate futureDate = LocalDate.now().plusDays(3);

        Exception exception = assertThrows(Exception.class, () -> {
            bookingService.createBooking(1L, pastDate, futureDate, 1L, false);
        });

        assertTrue(exception.getMessage().contains("cannot be in the past") ||
                exception.getMessage().contains("Booking failed"));
    }

    @Test
    void testEndDateBeforeStartDate() {
        LocalDate startDate = LocalDate.now().plusDays(5);
        LocalDate endDate = LocalDate.now().plusDays(2);

        Exception exception = assertThrows(Exception.class, () -> {
            bookingService.createBooking(1L, startDate, endDate, 1L, false);
        });

        assertTrue(exception.getMessage().contains("must be after start date") ||
                exception.getMessage().contains("Booking failed"));
    }
}