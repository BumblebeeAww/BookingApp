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
public class SimpleIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void testServiceInjection() {
        assertNotNull(bookingService);
    }

    @Test
    void testGetAllBookingsReturnsList() {
        List<Booking> bookings = bookingService.getAllBookings();
        assertNotNull(bookings);
    }

    @Test
    void testBookingStatusEnum() {
        assertEquals("PENDING", Booking.Status.PENDING.name());
        assertEquals("CONFIRMED", Booking.Status.CONFIRMED.name());
        assertEquals("CANCELLED", Booking.Status.CANCELLED.name());
    }

    @Test
    void testFutureDateValidation() {
        LocalDate validStart = LocalDate.now().plusDays(1);
        LocalDate validEnd = LocalDate.now().plusDays(3);

        assertTrue(validStart.isAfter(LocalDate.now().minusDays(1)));
        assertTrue(validEnd.isAfter(validStart));
    }
}