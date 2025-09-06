package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.api.dto.request.BookSeatRequest;
import org.bookingsystem.api.dto.response.BookingResponse;
import org.bookingsystem.config.BookingProperties;
import org.bookingsystem.domain.entity.Booking;
import org.bookingsystem.domain.entity.Seat;
import org.bookingsystem.model.BookingResponseStatus;
import org.bookingsystem.model.BookingStatus;
import org.bookingsystem.model.SeatStatus;
import org.bookingsystem.repository.BookingRepository;
import org.bookingsystem.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final RedisLockService redisLockService;
    private final IdempotencyService idempotencyService;
    private final RateLimitingService rateLimitingService;
    private final BookingProperties bookingProperties;

    @Transactional
    public BookingResponse bookSeat(BookSeatRequest request, String clientIp) {

        if (!rateLimitingService.allowRequest(clientIp)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Слишком много запросов");
        }

        String lockKey = "seat_lock:" + request.getEventId() + ":" + request.getSeatId();
        boolean lockAcquired = redisLockService.acquireLock(lockKey);

        if (!lockAcquired) {
            return createFailedResponse(BookingResponseStatus.TIMEOUT,
                    "Время операции истекло. Попробуйте еще раз");
        }

        try {
            Seat seat = seatRepository.findByEventIdAndId(request.getEventId(), request.getSeatId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Место не найдено"));

            if (seat.getStatus() != SeatStatus.FREE) {
                return createFailedResponse(BookingResponseStatus.SEAT_ALREADY_TAKEN,
                        "Место уже занято");
            }

            if (bookingRepository.existsActiveBookingForSeat(seat.getId())) {
                return createFailedResponse(BookingResponseStatus.SEAT_ALREADY_TAKEN,
                        "Место временно забронировано");
            }

            if (request.getIdempotencyKey() != null) {
                Optional<Booking> existing = idempotencyService.getBookingByKey(request.getIdempotencyKey());
                if (existing.isPresent()) {
                    return createSuccessResponse(existing.get());
                }
            }

            Booking booking = createBooking(request, seat);
            seat.setStatus(SeatStatus.BOOKED);

            try {
                seatRepository.save(seat);
                bookingRepository.save(booking);

                if (request.getIdempotencyKey() != null) {
                    idempotencyService.storeIdempotencyKey(request.getIdempotencyKey(), booking.getId());
                }

                return createSuccessResponse(booking);

            } catch (ObjectOptimisticLockingFailureException e) {
                return createFailedResponse(BookingResponseStatus.SEAT_ALREADY_TAKEN,
                        "Место только что заняли. Попробуйте выбрать другое место");
            }

        } finally {
            redisLockService.releaseLock(lockKey);
        }
    }

    private Booking createBooking(BookSeatRequest request, Seat seat) {
        Booking booking = new Booking();
        booking.setId(UUID.randomUUID().toString());
        booking.setUserId(request.getUserId());
        booking.setSeat(seat);
        booking.setStatus(BookingStatus.RESERVED);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(bookingProperties.getReservationTimeoutMinutes()));
        booking.setIdempotencyKey(request.getIdempotencyKey());
        return booking;
    }

    private BookingResponse createSuccessResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setStatus(BookingResponseStatus.SUCCESS.name());
        response.setBookingId(booking.getId());
        response.setExpiresAt(booking.getExpiresAt());
        response.setMessage("Бронирование успешно создано");
        return response;
    }

    private BookingResponse createFailedResponse(BookingResponseStatus status, String message) {
        BookingResponse response = new BookingResponse();
        response.setStatus(status.name());
        response.setMessage(message);
        return response;
    }
}