package com.samro.controller;

import com.samro.dto.request.CreateEventRequirementRequest;
import com.samro.dto.request.UpdateEventRequirementRequest;
import com.samro.dto.response.EventRequirementResponse;
import com.samro.service.EventRequirementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EventRequirementController {
    private final EventRequirementService requirementService;

    public EventRequirementController(EventRequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @PostMapping("/events/{eventId}/requirements")
    public ResponseEntity<EventRequirementResponse> create(
            @PathVariable Long eventId,
            @Valid @RequestBody CreateEventRequirementRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requirementService.create(eventId, req));
    }

    @GetMapping("/events/{eventId}/requirements")
    public List<EventRequirementResponse> listByEventId(@PathVariable Long eventId) {
        return requirementService.listByEventId(eventId);
    }

    @GetMapping("/requirements/{requirementId}")
    public EventRequirementResponse getById(@PathVariable Long requirementId) {
        return requirementService.getById(requirementId);
    }

    @PutMapping("/requirements/{requirementId}")
    public EventRequirementResponse update(
            @PathVariable Long requirementId,
            @RequestBody UpdateEventRequirementRequest req) {
        return requirementService.update(requirementId, req);
    }

    @DeleteMapping("/requirements/{requirementId}")
    public ResponseEntity<Void> delete(@PathVariable Long requirementId) {
        requirementService.delete(requirementId);
        return ResponseEntity.noContent().build();
    }
}
