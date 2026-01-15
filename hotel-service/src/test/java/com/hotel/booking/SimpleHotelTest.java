package com.hotel.booking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class SimpleHotelTest {
    @Test void testContextLoads() {
        assertTrue(true);
        System.out.println("Hotel service context loaded!");
    }
}