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
public class EventTypeBusinessType {
    private Long id;
    private Long eventTypeId;
    private Long businessTypeId;
    private Boolean isRequired;
    private Integer priorityWeight;
    private Instant createdAt;
}
