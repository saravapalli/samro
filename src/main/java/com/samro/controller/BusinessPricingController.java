package com.samro.controller;

import com.samro.dto.request.CreateBusinessPricingRequest;
import com.samro.dto.response.BusinessPricingResponse;
import com.samro.service.BusinessPricingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/businesses")
public class BusinessPricingController {
    private final BusinessPricingService pricingService;

    public BusinessPricingController(BusinessPricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/{businessId}/pricing")
    public ResponseEntity<BusinessPricingResponse> create(
            @PathVariable Long businessId,
            @Valid @RequestBody CreateBusinessPricingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pricingService.create(businessId, req));
    }

    @GetMapping("/{businessId}/pricing")
    public List<BusinessPricingResponse> list(@PathVariable Long businessId) {
        return pricingService.listByBusinessId(businessId);
    }
}
