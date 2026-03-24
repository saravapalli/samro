package com.samro.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    private Long id;
    private Long userId;
    private Long eventTypeId;
    private String title;
    private String location;
    private BigDecimal budget;
    private Integer guestCount;
    private LocalDate eventDate;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
