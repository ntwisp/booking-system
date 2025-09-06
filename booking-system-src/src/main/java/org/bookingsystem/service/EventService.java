package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.api.dto.request.CreateEventRequest;
import org.bookingsystem.api.dto.response.EventResponse;
import org.bookingsystem.api.dto.response.SeatInfo;
import org.bookingsystem.api.dto.response.SeatStatusDto;
import org.bookingsystem.api.dto.response.SeatsListResponse;
import org.bookingsystem.domain.entity.Event;
import org.bookingsystem.domain.entity.Seat;
import org.bookingsystem.model.SeatStatus;
import org.bookingsystem.repository.EventRepository;
import org.bookingsystem.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {
        Event event = new Event();
        event.setId("event-" + UUID.randomUUID().toString().substring(0, 8));
        event.setName(request.getName());
        event.setDate(request.getDate());

        Event savedEvent = eventRepository.save(event);

        createSeatsForEvent(savedEvent);

        return mapToEventResponse(savedEvent);
    }

    private void createSeatsForEvent(Event event) {
        List<Seat> seats = new ArrayList<>();

        for (int rowNumber = 0; rowNumber < 5; rowNumber++) {
            char rowLetter = (char) ('A' + rowNumber);

            for (int seatNumber = 1; seatNumber <= 10; seatNumber++) {
                Seat seat = new Seat();
                seat.setId("seat_" + rowLetter + seatNumber);
                seat.setEvent(event);
                seat.setRow(String.valueOf(rowLetter));
                seat.setNumber(String.valueOf(seatNumber));
                seat.setPrice(calculatePrice(rowNumber + 1));
                seat.setStatus(SeatStatus.FREE);
                seats.add(seat);
            }
        }

        seatRepository.saveAll(seats);
    }

    private BigDecimal calculatePrice(int row) {
        int basePrice = 2000 - (row - 1) * 200;
        return BigDecimal.valueOf(basePrice).setScale(2, RoundingMode.HALF_UP);
    }

    public SeatsListResponse getEventSeats(String eventId) {

        try {
            boolean eventExists = eventRepository.existsById(eventId);

            if (!eventExists) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Событие не найдено");
            }

            List<Seat> seats = seatRepository.findByEventId(eventId);

            SeatsListResponse response = new SeatsListResponse();
            response.setEventId(eventId);
            response.setSeats(seats.stream().map(this::mapToSeatInfo).toList());

            return response;

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Ошибка при получении списка мест", e);
        }
    }

    private EventResponse mapToEventResponse(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setName(event.getName());
        response.setDate(event.getDate());
        return response;
    }

    private SeatInfo mapToSeatInfo(Seat seat) {
        SeatInfo info = new SeatInfo();
        info.setId(seat.getId());
        info.setRow(seat.getRow());
        info.setNumber(seat.getNumber());
        info.setStatus(SeatStatusDto.valueOf(seat.getStatus().name()));
        info.setPrice(seat.getPrice());
        return info;
    }
}