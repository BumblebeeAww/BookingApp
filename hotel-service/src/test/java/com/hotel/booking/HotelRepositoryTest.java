package com.hotel.booking;

import com.hotel.booking.entity.Hotel;
import com.hotel.booking.repository.HotelRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class HotelRepositoryTest {
    @Autowired private HotelRepository hotelRepository;

    @Test void testSaveHotel() {
        Hotel hotel = new Hotel();
        hotel.setName("Test Hotel");
        Hotel saved = hotelRepository.save(hotel);
        assertNotNull(saved.getId());
    }
}