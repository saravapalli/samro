package com.samro.controller;

import com.samro.dto.request.BusinessSearchRequest;
import com.samro.dto.response.BusinessSearchResponse;
import com.samro.service.BusinessSearchService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/businesses")
public class BusinessSearchController {
    private final BusinessSearchService searchService;

    public BusinessSearchController(BusinessSearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public BusinessSearchResponse search(@RequestBody BusinessSearchRequest req) {
        return searchService.search(req != null ? req : new BusinessSearchRequest());
    }
}
