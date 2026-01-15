package com.hotel.booking.client;

import com.hotel.booking.dto.RoomAvailabilityRequest;
import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.dto.RoomReleaseRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@FeignClient(name = "hotel-service")
public interface HotelServiceClient {

    @GetMapping("/api/rooms/recommend")
    List<RoomDTO> getRecommendedRooms(
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate);

    @PostMapping("/api/rooms/{id}/confirm-availability")
    boolean confirmAvailability(
            @PathVariable("id") Long roomId,
            @RequestBody RoomAvailabilityRequest request);

    @PostMapping("/api/rooms/{id}/release")
    void releaseRoom(
            @PathVariable("id") Long roomId,
            @RequestBody RoomReleaseRequest request);
}