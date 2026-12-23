package com.hybrid.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TrainingSessionRequest(
        @NotNull Long weeklyPlanId,
        @NotNull Long sportId,
        @NotNull LocalDate scheduledDate,
        @Size(max = 40) String sessionType,
        @NotNull @Min(1) Short plannedDurationMin,
        @NotNull @Min(1) @Max(10) Short plannedRpe,
        @Min(1) Short actualDurationMin,
        @Min(1) @Max(10) Short actualRpe) {
}
