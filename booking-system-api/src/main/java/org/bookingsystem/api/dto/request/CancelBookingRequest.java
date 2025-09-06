package org.bookingsystem.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CancelBookingRequest {

    @NotBlank(message = "ID бронирования обязателен")
    @Size(max = 36, message = "ID бронирования не должен превышать 36 символов")
    private String bookingId;
}