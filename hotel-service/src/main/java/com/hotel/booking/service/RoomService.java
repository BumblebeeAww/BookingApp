package com.hotel.booking.service;

import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.entity.BookingLock;
import com.hotel.booking.entity.Hotel;
import com.hotel.booking.entity.Room;
import com.hotel.booking.repository.BookingLockRepository;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.HotelRepository;
import com.hotel.booking.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final BookingLockRepository bookingLockRepository;

    @Autowired
    public RoomService(
            RoomRepository roomRepository,
            HotelRepository hotelRepository,
            BookingRepository bookingRepository,
            BookingLockRepository bookingLockRepository) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
        this.bookingLockRepository = bookingLockRepository;
    }

    // 1. Создание комнаты (ADMIN)
    @Transactional
    public RoomDTO createRoomDTO(RoomDTO roomDTO) {
        Hotel hotel = hotelRepository.findById(roomDTO.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        Room room = new Room();
        room.setHotel(hotel);
        room.setNumber(roomDTO.getNumber());
        room.setAvailable(roomDTO.isAvailable());

        if (roomDTO.getTimesBooked() == null) {
            room.setTimesBooked(0);
        } else {
            room.setTimesBooked(roomDTO.getTimesBooked());
        }

        Room savedRoom = roomRepository.save(room);
        return convertToDTO(savedRoom);
    }

    // 2. Рекомендованные комнаты (сортировка по times_booked)
    public List<RoomDTO> getRecommendedRooms(LocalDate startDate, LocalDate endDate) {
        List<Room> rooms = roomRepository.findByAvailableTrueOrderByTimesBookedAsc();

        return rooms.stream()
                .filter(room -> isRoomAvailable(room.getId(), startDate, endDate))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 3. Все доступные комнаты
    public List<RoomDTO> getAvailableRooms(LocalDate startDate, LocalDate endDate) {
        List<Room> rooms = roomRepository.findByAvailableTrue();

        return rooms.stream()
                .filter(room -> isRoomAvailable(room.getId(), startDate, endDate))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 4. Подтверждение доступности с проверкой пересечения дат
    @Transactional
    public boolean confirmAvailability(Long roomId, LocalDate startDate, LocalDate endDate, String correlationId) {
        if (bookingLockRepository.findByCorrelationId(correlationId).isPresent()) {
            return true;
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.isAvailable()) {
            return false;
        }

        if (!isRoomAvailable(roomId, startDate, endDate)) {
            return false;
        }

        List<BookingLock> overlappingLocks = bookingLockRepository.findOverlappingLocks(
                roomId, startDate, endDate
        );

        if (!overlappingLocks.isEmpty()) {
            return false;
        }

        BookingLock lock = new BookingLock();
        lock.setCorrelationId(correlationId);
        lock.setRoomId(roomId);
        lock.setStartDate(startDate);
        lock.setEndDate(endDate);
        lock.setLockedAt(LocalDateTime.now());

        bookingLockRepository.save(lock);

        room.setTimesBooked(room.getTimesBooked() + 1);
        roomRepository.save(room);

        return true;
    }

    // 5. Освобождение комнаты
    @Transactional
    public void releaseRoom(Long roomId, String correlationId) {
        bookingLockRepository.findByCorrelationId(correlationId)
                .ifPresent(lock -> bookingLockRepository.delete(lock));
    }

    // 6. Вспомогательные методы
    private boolean isRoomAvailable(Long roomId, LocalDate startDate, LocalDate endDate) {
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
                roomId, startDate, endDate
        );
        return overlappingBookings.isEmpty();
    }

    private RoomDTO convertToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getId());
        dto.setNumber(room.getNumber());
        dto.setHotelId(room.getHotel().getId());
        dto.setAvailable(room.isAvailable());
        dto.setTimesBooked(room.getTimesBooked());
        return dto;
    }

    // 7. Получение статистики (ADMIN)
    public List<RoomDTO> getRoomStatistics() {
        return roomRepository.findAll().stream()
                .map(this::convertToDTO)
                .sorted((r1, r2) -> Integer.compare(r2.getTimesBooked(), r1.getTimesBooked()))
                .collect(Collectors.toList());
    }

    // 8. Получение комнаты по ID
    public RoomDTO getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
        return convertToDTO(room);
    }

    // 9. Обновление комнаты
    @Transactional
    public RoomDTO updateRoom(Long id, RoomDTO roomDTO) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (roomDTO.getNumber() != null) {
            room.setNumber(roomDTO.getNumber());
        }
        if (roomDTO.getHotelId() != null) {
            Hotel hotel = hotelRepository.findById(roomDTO.getHotelId())
                    .orElseThrow(() -> new RuntimeException("Hotel not found"));
            room.setHotel(hotel);
        }
        if (roomDTO.isAvailable() != room.isAvailable()) {
            room.setAvailable(roomDTO.isAvailable());
        }
        if (roomDTO.getTimesBooked() != null) {
            room.setTimesBooked(roomDTO.getTimesBooked());
        }

        Room updatedRoom = roomRepository.save(room);
        return convertToDTO(updatedRoom);
    }

    // 10. Удаление комнаты
    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Room not found with id: " + id);
        }
        roomRepository.deleteById(id);
    }
}