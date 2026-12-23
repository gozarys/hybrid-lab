package com.hybrid.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record WeeklyPlanCreateRequest(@NotNull LocalDate weekStartDate) {
}
