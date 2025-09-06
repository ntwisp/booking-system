package org.bookingsystem.repository;

import org.bookingsystem.domain.entity.Booking;
import org.bookingsystem.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    List<Booking> findByExpiresAtBeforeAndStatus(LocalDateTime now, BookingStatus status);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.seat.id = :seatId AND b.status IN ('RESERVED', 'CONFIRMED')")
    boolean existsActiveBookingForSeat(@Param("seatId") String seatId);
}