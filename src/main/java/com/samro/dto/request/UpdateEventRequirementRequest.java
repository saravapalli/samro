package com.samro.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventRequirementRequest {
    private Long businessTypeId;
    private String title;
    private BigDecimal budgetAllocated;
    private String status;
    private List<KeyValueDto> metadata;
}
