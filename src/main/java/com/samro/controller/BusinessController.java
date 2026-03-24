package com.samro.controller;

import com.samro.dto.request.CreateBusinessRequest;
import com.samro.dto.request.UpdateBusinessRequest;
import com.samro.dto.response.BusinessResponse;
import com.samro.dto.response.PageResponse;
import com.samro.service.BusinessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/businesses")
public class BusinessController {
    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @PostMapping
    public ResponseEntity<BusinessResponse> create(@Valid @RequestBody CreateBusinessRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.create(req));
    }

    @GetMapping("/{businessId}")
    public BusinessResponse getById(@PathVariable Long businessId) {
        return businessService.getById(businessId);
    }

    @GetMapping
    public PageResponse<BusinessResponse> list(
            @RequestParam(required = false) Long businessTypeId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return businessService.list(businessTypeId, location, minRating, page, size);
    }

    @PutMapping("/{businessId}")
    public BusinessResponse update(@PathVariable Long businessId, @RequestBody UpdateBusinessRequest req) {
        return businessService.update(businessId, req);
    }

    @DeleteMapping("/{businessId}")
    public ResponseEntity<Void> delete(@PathVariable Long businessId) {
        businessService.delete(businessId);
        return ResponseEntity.noContent().build();
    }
}
