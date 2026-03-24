package com.samro.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessSearchRequest {
    private Long businessTypeId;
    private String location;
    private java.math.BigDecimal maxBudget;
    private List<KeyValueDto> filters;
    private Integer limit;
}
