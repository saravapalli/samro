package com.samro.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMatchStatusRequest {
    @Pattern(regexp = "suggested|viewed|shortlisted|rejected")
    private String status;
}
