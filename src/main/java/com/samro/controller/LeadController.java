package com.samro.controller;

import com.samro.dto.request.CreateLeadFromMatchRequest;
import com.samro.dto.request.CreateLeadRequest;
import com.samro.dto.request.UpdateLeadStatusRequest;
import com.samro.dto.response.LeadResponse;
import com.samro.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LeadController {
    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping("/matches/{matchId}/lead")
    public ResponseEntity<LeadResponse> createFromMatch(
            @PathVariable Long matchId,
            @RequestBody(required = false) CreateLeadFromMatchRequest req) {
        var request = req != null ? req : new CreateLeadFromMatchRequest();
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.createFromMatch(matchId, request));
    }

    @PostMapping("/leads")
    public ResponseEntity<LeadResponse> create(@Valid @RequestBody CreateLeadRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.create(req));
    }

    @GetMapping("/leads/{leadId}")
    public LeadResponse getById(@PathVariable Long leadId) {
        return leadService.getById(leadId);
    }

    @GetMapping("/events/{eventId}/leads")
    public List<LeadResponse> listByEventId(@PathVariable Long eventId) {
        return leadService.listByEventId(eventId);
    }

    @GetMapping("/businesses/{businessId}/leads")
    public List<LeadResponse> listByBusinessId(@PathVariable Long businessId) {
        return leadService.listByBusinessId(businessId);
    }

    @PatchMapping("/leads/{leadId}")
    public LeadResponse updateStatus(@PathVariable Long leadId, @Valid @RequestBody UpdateLeadStatusRequest req) {
        return leadService.updateStatus(leadId, req);
    }
}
