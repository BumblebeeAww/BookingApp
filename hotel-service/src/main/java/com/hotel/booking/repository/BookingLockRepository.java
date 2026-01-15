package com.hotel.booking.repository;


import com.hotel.booking.entity.BookingLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingLockRepository extends JpaRepository<BookingLock, String> {
    Optional<BookingLock> findByCorrelationId(String correlationId);

    @Query("SELECT bl FROM BookingLock bl WHERE bl.roomId = :roomId " +
            "AND ((bl.startDate BETWEEN :startDate AND :endDate) OR " +
            "(bl.endDate BETWEEN :startDate AND :endDate) OR " +
            "(bl.startDate <= :startDate AND bl.endDate >= :endDate))")
    List<BookingLock> findOverlappingLocks(@Param("roomId") Long roomId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}