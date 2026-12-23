package com.hybrid.api.dto;

import com.hybrid.domain.enums.ExperienceLevel;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AthleteProfileRequest(
        @NotNull ExperienceLevel experienceLevel,
        @Size(max = 50) String primaryGoal,
        @NotNull @Min(0) @Max(127) Short availableDaysMask) {
}
