package org.bookingsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bookingsystem.api.controller.EventController;
import org.bookingsystem.api.dto.request.CreateEventRequest;
import org.bookingsystem.api.dto.response.EventResponse;
import org.bookingsystem.api.dto.response.SeatsListResponse;
import org.bookingsystem.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EventControllerImpl implements EventController {

    private final EventService eventService;

    @Override
    public ResponseEntity<EventResponse> createEvent(@Valid CreateEventRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(201).body(response);
    }

    @Override
    public ResponseEntity<SeatsListResponse> getEventSeats(@PathVariable("eventId") String eventId) {
        SeatsListResponse response = eventService.getEventSeats(eventId);
        return ResponseEntity.ok(response);
    }
}