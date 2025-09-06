package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.domain.entity.Booking;
import org.bookingsystem.repository.BookingRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final BookingRepository bookingRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public Optional<Booking> getBookingByKey(String idempotencyKey) {
        String bookingId = stringRedisTemplate.opsForValue().get("idempotency:" + idempotencyKey);
        if (bookingId != null) {
            Optional<Booking> booking = bookingRepository.findById(bookingId);
            if (booking.isPresent()) {
                return booking;
            } else {
                stringRedisTemplate.delete("idempotency:" + idempotencyKey);
            }
        }

        Optional<Booking> booking = bookingRepository.findByIdempotencyKey(idempotencyKey);
        booking.ifPresent(value -> stringRedisTemplate.opsForValue().set(
                "idempotency:" + idempotencyKey,
                value.getId(),
                24, TimeUnit.HOURS
        ));

        return booking;
    }

    public void storeIdempotencyKey(String idempotencyKey, String bookingId) {
        stringRedisTemplate.opsForValue().set(
                "idempotency:" + idempotencyKey,
                bookingId,
                24, TimeUnit.HOURS
        );
    }
}