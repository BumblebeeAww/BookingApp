package com.hotel.booking.controller;

import com.hotel.booking.dto.RoomAvailabilityRequest;
import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.dto.RoomReleaseRequest;
import com.hotel.booking.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Room Management", description = "API for room operations")
public class RoomController {

    private final RoomService roomService;

    @Autowired
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // 1. Создание комнаты (ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new room")
    public ResponseEntity<RoomDTO> createRoom(@RequestBody RoomDTO room) {
        RoomDTO createdRoom = roomService.createRoomDTO(room);
        return ResponseEntity.ok(createdRoom);
    }

    // 2. Рекомендованные комнаты (USER)
    @GetMapping("/recommend")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get recommended rooms sorted by booking frequency")
    public ResponseEntity<List<RoomDTO>> getRecommendedRooms(
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        List<RoomDTO> rooms = roomService.getRecommendedRooms(startDate, endDate);
        return ResponseEntity.ok(rooms);
    }

    // 3. Все доступные комнаты (USER)
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get all available rooms")
    public ResponseEntity<List<RoomDTO>> getAvailableRooms(
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        List<RoomDTO> rooms = roomService.getAvailableRooms(startDate, endDate);
        return ResponseEntity.ok(rooms);
    }

    // 4. Статистика загруженности (ADMIN)
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get room booking statistics")
    public ResponseEntity<List<RoomDTO>> getRoomStatistics() {
        List<RoomDTO> stats = roomService.getRoomStatistics();
        return ResponseEntity.ok(stats);
    }

    // 5. Подтверждение доступности (INTERNAL)
    @PostMapping("/{id}/confirm-availability")
    @Operation(summary = "Confirm room availability", hidden = true)
    public ResponseEntity<Boolean> confirmAvailability(
            @PathVariable("id") Long id,
            @RequestBody RoomAvailabilityRequest request) {

        if (request.getStartDate() == null || request.getEndDate() == null) {
            return ResponseEntity.badRequest().body(false);
        }

        boolean success = roomService.confirmAvailability(
                id,
                request.getStartDate(),
                request.getEndDate(),
                request.getCorrelationId()
        );
        return ResponseEntity.ok(success);
    }

    // 6. Освобождение комнаты (INTERNAL)
    @PostMapping("/{id}/release")
    @Operation(summary = "Release room lock", hidden = true)
    public ResponseEntity<Void> releaseRoom(
            @PathVariable("id") Long id,
            @RequestBody RoomReleaseRequest request) {
        roomService.releaseRoom(id, request.getCorrelationId());
        return ResponseEntity.ok().build();
    }

    // 7. Получение комнаты по ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get room by ID")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable("id") Long id) {
        RoomDTO room = roomService.getRoomById(id);
        return ResponseEntity.ok(room);
    }

    // 8. Обновление комнаты (ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room")
    public ResponseEntity<RoomDTO> updateRoom(
            @PathVariable("id") Long id,
            @RequestBody RoomDTO room) {
        RoomDTO updatedRoom = roomService.updateRoom(id, room);
        return ResponseEntity.ok(updatedRoom);
    }

    // 9. Удаление комнаты (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete room")
    public ResponseEntity<Void> deleteRoom(@PathVariable("id") Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok().build();
    }
}