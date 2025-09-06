package org.bookingsystem.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Статус места",
        allowableValues = {"FREE", "BOOKED", "PAID"},
        example = "FREE")
public enum SeatStatusDto {

    FREE,
    BOOKED,
    PAID
}