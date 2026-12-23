package com.hybrid.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FixedScheduleSlotRequest(
        @NotNull Long sportId,
        @NotNull @Min(1) @Max(7) Short dayOfWeek,
        @NotNull @Min(1) Short defaultDurationMin,
        @NotNull @Min(1) @Max(10) Short defaultRpe,
        @NotNull Boolean isActive) {
}
