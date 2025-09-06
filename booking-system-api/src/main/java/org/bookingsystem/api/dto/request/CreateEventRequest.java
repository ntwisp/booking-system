package org.bookingsystem.api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateEventRequest {

    @NotBlank(message = "Название мероприятия обязательно")
    @Size(min = 1, max = 255, message = "Название мероприятия должно содержать от 1 до 255 символов")
    private String name;

    @NotNull(message = "Дата мероприятия обязательна")
    @Future(message = "Дата мероприятия должна быть в будущем")
    private LocalDateTime date;
}