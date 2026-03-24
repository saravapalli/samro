package com.samro.controller;

import com.samro.dto.request.CreateBusinessPricingRequest;
import com.samro.dto.response.BusinessPricingResponse;
import com.samro.service.BusinessPricingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/business-pricing")
public class BusinessPricingIdController {
    private final BusinessPricingService pricingService;

    public BusinessPricingIdController(BusinessPricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PutMapping("/{pricingId}")
    public BusinessPricingResponse update(
            @PathVariable Long pricingId,
            @Valid @RequestBody CreateBusinessPricingRequest req) {
        return pricingService.update(pricingId, req);
    }

    @DeleteMapping("/{pricingId}")
    public ResponseEntity<Void> delete(@PathVariable Long pricingId) {
        pricingService.delete(pricingId);
        return ResponseEntity.noContent().build();
    }
}
