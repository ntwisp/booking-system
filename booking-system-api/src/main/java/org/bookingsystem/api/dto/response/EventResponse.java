package org.bookingsystem.api.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EventResponse {

    private String id;
    private String name;
    private LocalDateTime date;
}