package com.samro.controller;

import com.samro.dto.request.CreateEventRequest;
import com.samro.dto.request.UpdateEventRequest;
import com.samro.dto.response.EventResponse;
import com.samro.dto.response.PageResponse;
import com.samro.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.create(req));
    }

    @GetMapping("/{eventId}")
    public EventResponse getById(@PathVariable Long eventId) {
        return eventService.getById(eventId);
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> delete(@PathVariable Long eventId) {
        eventService.delete(eventId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{eventId}")
    public EventResponse update(@PathVariable Long eventId, @RequestBody UpdateEventRequest req) {
        return eventService.update(eventId, req);
    }
}
