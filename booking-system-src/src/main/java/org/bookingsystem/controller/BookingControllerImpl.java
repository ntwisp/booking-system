package org.bookingsystem.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bookingsystem.api.controller.BookingController;
import org.bookingsystem.api.dto.request.BookSeatRequest;
import org.bookingsystem.api.dto.request.CancelBookingRequest;
import org.bookingsystem.api.dto.response.BookingResponse;
import org.bookingsystem.api.dto.response.CancelResponse;
import org.bookingsystem.service.BookingCancellationService;
import org.bookingsystem.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BookingControllerImpl implements BookingController {

    private final BookingService bookingService;
    private final BookingCancellationService cancellationService;

    @Override
    public ResponseEntity<BookingResponse> bookSeat(@Valid BookSeatRequest request, HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        BookingResponse response = bookingService.bookSeat(request, clientIp);
        return ResponseEntity.status(getHttpStatus(response.getStatus())).body(response);
    }

    @Override
    public ResponseEntity<CancelResponse> cancelBooking(@Valid CancelBookingRequest request) {
        CancelResponse response = cancellationService.cancelBooking(request);
        return ResponseEntity.ok(response);
    }

    private HttpStatus getHttpStatus(String status) {
        return switch (status) {
            case "SUCCESS" -> HttpStatus.OK;
            case "SEAT_ALREADY_TAKEN" -> HttpStatus.CONFLICT;
            case "TIMEOUT" -> HttpStatus.REQUEST_TIMEOUT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}