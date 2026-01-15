package com.hotel.booking.repository;

import com.hotel.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    Optional<Booking> findByCorrelationId(String correlationId);

    List<Booking> findByStatus(Booking.Status status);

    List<Booking> findByRoomId(Long roomId);
    List<Booking> findByUserIdAndStatus(Long userId, Booking.Status status);

    // Проверка пересечения дат
    @Query("SELECT b FROM Booking b WHERE b.roomId = :roomId " +
            "AND b.status = com.hotel.booking.entity.Booking.Status.CONFIRMED " +
            "AND ((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM Booking b WHERE b.status = com.hotel.booking.entity.Booking.Status.PENDING " +
            "AND b.createdAt < :cutoffTime")
    List<Booking> findExpiredPendingBookings(@Param("cutoffTime") LocalDate cutoffTime);
}