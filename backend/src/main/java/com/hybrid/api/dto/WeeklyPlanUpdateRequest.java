package com.hybrid.api.dto;

import com.hybrid.domain.enums.WeeklyPlanStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WeeklyPlanUpdateRequest(
        @NotNull WeeklyPlanStatus status,
        @Min(1) @Max(5) Short fatigueLevel,
        String adaptationNote) {
}
