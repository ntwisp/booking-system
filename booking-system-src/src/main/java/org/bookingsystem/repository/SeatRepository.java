package org.bookingsystem.repository;

import org.bookingsystem.domain.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, String> {

    List<Seat> findByEventId(String eventId);

    Optional<Seat> findByEventIdAndId(String eventId, String id);
}