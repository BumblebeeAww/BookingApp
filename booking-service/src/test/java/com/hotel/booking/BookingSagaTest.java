package com.hotel.booking;

import com.hotel.booking.client.HotelServiceClient;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class BookingSagaTest {

    @Autowired
    private BookingService bookingService;

    @MockBean
    private HotelServiceClient hotelServiceClient;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void testSagaCompensation_WhenHotelServiceFails() {
        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(false); // Симулируем отказ

        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(101L, startDate, endDate, 1L, false);
        });

        assertTrue(exception.getMessage().contains("Booking failed"));

        verify(hotelServiceClient, atLeastOnce()).confirmAvailability(anyLong(), any());
    }
}