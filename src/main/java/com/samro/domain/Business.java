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
public class Business {
    private Long id;
    private Long businessTypeId;
    private String name;
    private String description;
    private String location;
    private BigDecimal rating;
    private Instant createdAt;
    private Instant updatedAt;
}
