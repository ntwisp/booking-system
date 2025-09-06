package org.bookingsystem.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.bookingsystem.api.constant.ApiConstants;
import org.bookingsystem.api.dto.request.CreateEventRequest;
import org.bookingsystem.api.dto.response.EventResponse;
import org.bookingsystem.api.dto.response.SeatsListResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Events", description = "API для управления событиями и получения информации о местах")
@RequestMapping(ApiConstants.EVENTS_URL)
public interface EventController {

    @Operation(
            summary = "Создать новое событие",
            description = "Добавление нового мероприятия в систему"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Событие создано"),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @PostMapping
    ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request);

    @Operation(
            summary = "Получить список мест для события",
            description = "Получение информации о всех местах и их статусах для указанного события"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список мест получен"),
            @ApiResponse(responseCode = "404", description = "Событие не найдено"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @GetMapping("/{eventId}/seats")
    ResponseEntity<SeatsListResponse> getEventSeats(@PathVariable("eventId") String eventId);
}