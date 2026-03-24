package com.samro.controller;

import com.samro.dto.request.GenerateMatchesRequest;
import com.samro.dto.request.UpdateMatchStatusRequest;
import com.samro.dto.response.GenerateMatchesResponse;
import com.samro.dto.response.MatchResponse;
import com.samro.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/requirements/{requirementId}/matches/generate")
    public ResponseEntity<GenerateMatchesResponse> generate(
            @PathVariable Long requirementId,
            @RequestBody(required = false) GenerateMatchesRequest req) {
        var request = req != null ? req : new GenerateMatchesRequest();
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.generateMatches(requirementId, request));
    }

    @GetMapping("/requirements/{requirementId}/matches")
    public List<MatchResponse> listByRequirementId(@PathVariable Long requirementId) {
        return matchService.listByRequirementId(requirementId);
    }

    @GetMapping("/events/{eventId}/matches")
    public List<MatchResponse> listByEventId(@PathVariable Long eventId) {
        return matchService.listByEventId(eventId);
    }

    @PatchMapping("/matches/{matchId}")
    public MatchResponse updateStatus(@PathVariable Long matchId, @Valid @RequestBody UpdateMatchStatusRequest req) {
        return matchService.updateStatus(matchId, req);
    }
}
