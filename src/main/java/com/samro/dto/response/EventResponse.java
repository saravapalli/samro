package com.samro.dto.response;

import com.samro.dto.KeyValueDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private Long userId;
    private Long eventTypeId;
    private String title;
    private String location;
    private BigDecimal budget;
    private Integer guestCount;
    private LocalDate eventDate;
    private String status;
    private List<KeyValueDto> metadata;
    private List<EventRequirementSummaryResponse> requirements;
}
