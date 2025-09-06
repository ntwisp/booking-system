package org.bookingsystem.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bookingsystem.domain.entity.Booking;
import org.bookingsystem.model.BookingStatus;
import org.bookingsystem.model.SeatStatus;
import org.bookingsystem.repository.BookingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingCleanupScheduler {

    private final BookingRepository bookingRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cleanupExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> expiredBookings = bookingRepository
                .findByExpiresAtBeforeAndStatus(now, BookingStatus.RESERVED);

        if (!expiredBookings.isEmpty()) {
            expiredBookings.forEach(booking -> {
                booking.setStatus(BookingStatus.EXPIRED);
                booking.getSeat().setStatus(SeatStatus.FREE);
            });
            bookingRepository.saveAll(expiredBookings);
            log.info("Cleaned up {} expired bookings", expiredBookings.size());
        }
    }
}