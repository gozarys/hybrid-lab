package com.hybrid.api.dto;

import java.time.LocalDate;

import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.persistence.entity.TrainingSession;

public record TrainingSessionResponse(
        Long id,
        Long weeklyPlanId,
        Long sportId,
        LocalDate scheduledDate,
        String sessionType,
        SessionSource source,
        SessionStatus status,
        Short plannedDurationMin,
        Short plannedRpe,
        Short actualDurationMin,
        Short actualRpe) {

    public static TrainingSessionResponse from(TrainingSession session) {
        return new TrainingSessionResponse(
                session.id,
                session.weeklyPlan.id,
                session.sport.id,
                session.scheduledDate,
                session.sessionType,
                session.source,
                session.status,
                session.plannedDurationMin,
                session.plannedRpe,
                session.actualDurationMin,
                session.actualRpe);
    }
}
