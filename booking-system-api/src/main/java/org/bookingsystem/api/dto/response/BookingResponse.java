package org.bookingsystem.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookingResponse {

    @Schema(description = "Статус бронирования",
            allowableValues = {"SUCCESS", "SEAT_ALREADY_TAKEN", "TIMEOUT", "ERROR"},
            example = "SUCCESS")
    private String status;

    @Schema(description = "ID бронирования", example = "book-789")
    private String bookingId;

    @Schema(description = "Сообщение о результате", example = "Booking successful")
    private String message;

    @Schema(description = "Время истечения брони", example = "2025-08-20T12:00:00Z")
    private LocalDateTime expiresAt;
}