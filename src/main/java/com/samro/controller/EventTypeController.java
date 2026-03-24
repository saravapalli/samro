package com.samro.controller;

import com.samro.dto.request.CreateEventTypeRequest;
import com.samro.dto.response.BusinessTypeMappingResponse;
import com.samro.dto.response.EventTypeResponse;
import com.samro.service.EventTypeBusinessTypeService;
import com.samro.service.EventTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/event-types")
public class EventTypeController {
    private final EventTypeService eventTypeService;
    private final EventTypeBusinessTypeService eventTypeBusinessTypeService;

    public EventTypeController(EventTypeService eventTypeService, EventTypeBusinessTypeService eventTypeBusinessTypeService) {
        this.eventTypeService = eventTypeService;
        this.eventTypeBusinessTypeService = eventTypeBusinessTypeService;
    }

    @GetMapping
    public List<EventTypeResponse> list() {
        return eventTypeService.list();
    }

    @PostMapping
    public ResponseEntity<EventTypeResponse> create(@RequestBody CreateEventTypeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTypeService.create(req));
    }

    @GetMapping("/{eventTypeId}/business-types")
    public List<BusinessTypeMappingResponse> listBusinessTypes(@PathVariable Long eventTypeId) {
        return eventTypeBusinessTypeService.listByEventTypeId(eventTypeId);
    }
}
