package com.samro.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventRequest {
    private String title;
    private String location;
    private BigDecimal budget;
    private Integer guestCount;
    private LocalDate eventDate;
    private String status;
    private List<KeyValueDto> metadata;
}
