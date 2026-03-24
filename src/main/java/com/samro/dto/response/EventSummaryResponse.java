package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventSummaryResponse {
    private Long id;
    private String title;
    private String location;
    private BigDecimal budget;
    private Integer guestCount;
    private LocalDate eventDate;
    private String status;
}
