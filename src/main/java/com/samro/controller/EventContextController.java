package com.samro.controller;

import com.samro.dto.response.EventContextResponse;
import com.samro.service.EventContextService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventContextController {
    private final EventContextService eventContextService;

    public EventContextController(EventContextService eventContextService) {
        this.eventContextService = eventContextService;
    }

    @GetMapping("/{eventId}/context")
    public EventContextResponse getContext(@PathVariable Long eventId) {
        return eventContextService.getEventContext(eventId);
    }
}
