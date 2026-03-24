package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequirementSummaryResponse {
    private Long id;
    private Long businessTypeId;
    private String title;
    private BigDecimal budgetAllocated;
    private String status;
}
