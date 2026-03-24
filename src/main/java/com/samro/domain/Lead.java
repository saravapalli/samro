package com.samro.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Lead {
    private Long id;
    private Long eventId;
    private Long eventRequirementId;
    private Long businessId;
    private Long userId;
    private String status;
    private String message;
    private Instant createdAt;
    private Instant updatedAt;
}
