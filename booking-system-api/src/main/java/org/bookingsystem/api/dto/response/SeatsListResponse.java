package org.bookingsystem.api.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class SeatsListResponse {

    private String eventId;
    private List<SeatInfo> seats;
}