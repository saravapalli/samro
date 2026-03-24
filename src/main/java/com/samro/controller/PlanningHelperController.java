package com.samro.controller;

import com.samro.dto.request.AutoGenerateRequirementsRequest;
import com.samro.dto.response.AutoGenerateRequirementsResponse;
import com.samro.dto.response.BusinessTypeMappingResponse;
import com.samro.service.PlanningHelperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class PlanningHelperController {
    private final PlanningHelperService planningHelperService;

    public PlanningHelperController(PlanningHelperService planningHelperService) {
        this.planningHelperService = planningHelperService;
    }

    @GetMapping("/{eventId}/suggested-business-types")
    public List<BusinessTypeMappingResponse> getSuggestedBusinessTypes(@PathVariable Long eventId) {
        return planningHelperService.getSuggestedBusinessTypes(eventId);
    }

    @PostMapping("/{eventId}/requirements/auto-generate")
    public ResponseEntity<AutoGenerateRequirementsResponse> autoGenerate(
            @PathVariable Long eventId,
            @RequestBody(required = false) AutoGenerateRequirementsRequest req) {
        var request = req != null ? req : new AutoGenerateRequirementsRequest();
        return ResponseEntity.status(HttpStatus.CREATED).body(planningHelperService.autoGenerateRequirements(eventId, request));
    }
}
