package org.bookingsystem.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SeatInfo {

    @Schema(description = "ID места", example = "A12")
    private String id;

    @Schema(description = "Ряд", example = "A")
    private String row;

    @Schema(description = "Номер места в ряду", example = "12")
    private String number;

    @Schema(description = "Статус места",
            allowableValues = {"FREE", "BOOKED", "PAID"},
            example = "FREE")
    private SeatStatusDto status;

    @Schema(description = "Цена места", example = "1000.00")
    private BigDecimal price;
}