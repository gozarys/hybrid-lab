package com.hybrid.persistence.repository;

import java.util.List;
import java.util.Optional;

import com.hybrid.persistence.entity.TrainingSession;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TrainingSessionRepository implements PanacheRepository<TrainingSession> {

    public List<TrainingSession> listByWeeklyPlanId(Long weeklyPlanId) {
        return list("weeklyPlan.id = ?1 order by scheduledDate, id", weeklyPlanId);
    }

    public Optional<TrainingSession> findByIdAndWeeklyPlanAndUser(
            Long sessionId,
            Long weeklyPlanId,
            Long userId) {
        return find(
                "id = ?1 and weeklyPlan.id = ?2 and weeklyPlan.user.id = ?3",
                sessionId,
                weeklyPlanId,
                userId).firstResultOptional();
    }
}
