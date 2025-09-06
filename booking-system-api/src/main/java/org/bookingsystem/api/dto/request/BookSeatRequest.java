package org.bookingsystem.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BookSeatRequest {

    @NotBlank(message = "ID мероприятия обязателен")
    @Size(max = 36, message = "ID мероприятия не должен превышать 36 символов")
    private String eventId;

    @NotBlank(message = "ID места обязательно")
    @Size(max = 36, message = "ID места не должен превышать 36 символов")
    private String seatId;

    @NotBlank(message = "ID пользователя обязателен")
    @Size(max = 36, message = "ID пользователя не должен превышать 36 символов")
    private String userId;

    @Size(max = 255, message = "Ключ идемпотентности не должен превышать 255 символов")
    private String idempotencyKey;
}