package com.samro.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class EventRequirement {
    private Long id;
    private Long eventId;
    private Long businessTypeId;
    private String title;
    private BigDecimal budgetAllocated;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
