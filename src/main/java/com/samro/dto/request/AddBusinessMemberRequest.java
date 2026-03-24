package com.samro.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddBusinessMemberRequest {
    @NotNull
    private Long userId;
    @Pattern(regexp = "owner|staff")
    private String role;
}
