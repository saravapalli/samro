package com.samro.controller;

import com.samro.dto.request.CreateEventTypeBusinessTypeRequest;
import com.samro.dto.response.EventTypeBusinessTypeResponse;
import com.samro.service.EventTypeBusinessTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/event-type-business-types")
public class EventTypeBusinessTypeController {
    private final EventTypeBusinessTypeService service;

    public EventTypeBusinessTypeController(EventTypeBusinessTypeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EventTypeBusinessTypeResponse> create(@Valid @RequestBody CreateEventTypeBusinessTypeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }
}
