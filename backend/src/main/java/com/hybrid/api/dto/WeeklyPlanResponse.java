package com.hybrid.api.dto;

import java.time.LocalDate;

import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.WeeklyPlan;

public record WeeklyPlanResponse(
        Long id,
        Long userId,
        LocalDate weekStartDate,
        WeeklyPlanStatus status,
        Short fatigueLevel,
        String adaptationNote) {

    public static WeeklyPlanResponse from(WeeklyPlan plan) {
        return new WeeklyPlanResponse(
                plan.id,
                plan.user.id,
                plan.weekStartDate,
                plan.status,
                plan.fatigueLevel,
                plan.adaptationNote);
    }
}
