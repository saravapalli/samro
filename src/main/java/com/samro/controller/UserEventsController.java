package com.samro.controller;

import com.samro.dto.response.EventResponse;
import com.samro.service.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserEventsController {
    private final EventService eventService;

    public UserEventsController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/{userId}/events")
    public List<EventResponse> listEvents(@PathVariable Long userId) {
        return eventService.listByUserId(userId);
    }
}
