package org.bookingsystem.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.bookingsystem.api.constant.ApiConstants;
import org.bookingsystem.api.dto.request.BookSeatRequest;
import org.bookingsystem.api.dto.request.CancelBookingRequest;
import org.bookingsystem.api.dto.response.BookingResponse;
import org.bookingsystem.api.dto.response.CancelResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Booking", description = "API для бронирования и отмены бронирования билетов")
@RequestMapping(ApiConstants.BASE_URL)
public interface BookingController {

    @Operation(
            summary = "Забронировать место",
            description = "Попытка забронировать выбранное место на мероприятии. Поддерживает идемпотентность через Idempotency-Key."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное бронирование"),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "409", description = "Место уже занято"),
            @ApiResponse(responseCode = "429", description = "Слишком много запросов"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @PostMapping("/book")
    ResponseEntity<BookingResponse> bookSeat(@Valid @RequestBody BookSeatRequest request, HttpServletRequest httpRequest);

    @Operation(
            summary = "Отменить бронирование",
            description = "Отмена существующего бронирования по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бронирование отменено"),
            @ApiResponse(responseCode = "404", description = "Бронирование не найдено"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @PostMapping("/cancel")
    ResponseEntity<CancelResponse> cancelBooking(@Valid @RequestBody CancelBookingRequest request);
}