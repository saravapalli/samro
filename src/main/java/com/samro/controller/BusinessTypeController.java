package com.samro.controller;

import com.samro.dto.request.CreateBusinessTypeRequest;
import com.samro.dto.response.BusinessTypeResponse;
import com.samro.service.BusinessTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/business-types")
public class BusinessTypeController {
    private final BusinessTypeService businessTypeService;

    public BusinessTypeController(BusinessTypeService businessTypeService) {
        this.businessTypeService = businessTypeService;
    }

    @GetMapping
    public List<BusinessTypeResponse> list() {
        return businessTypeService.list();
    }

    @PostMapping
    public ResponseEntity<BusinessTypeResponse> create(@RequestBody CreateBusinessTypeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessTypeService.create(req));
    }
}
