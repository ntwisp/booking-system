package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.api.dto.request.CancelBookingRequest;
import org.bookingsystem.api.dto.response.CancelResponse;
import org.bookingsystem.domain.entity.Booking;
import org.bookingsystem.model.BookingStatus;
import org.bookingsystem.model.SeatStatus;
import org.bookingsystem.repository.BookingRepository;
import org.bookingsystem.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingCancellationService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public CancelResponse cancelBooking(CancelBookingRequest request) {
        Optional<Booking> bookingOpt = bookingRepository.findById(request.getBookingId());

        if (bookingOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Бронирование не найдено");
        }

        Booking booking = bookingOpt.get();

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Невозможно отменить бронирование в текущем статусе");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.getSeat().setStatus(SeatStatus.FREE);

        bookingRepository.save(booking);
        seatRepository.save(booking.getSeat());

        CancelResponse response = new CancelResponse();
        response.setStatus("SUCCESS");
        response.setMessage("Бронирование успешно отменено");
        return response;
    }
}