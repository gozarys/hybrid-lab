package com.hybrid.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.hybrid.persistence.entity.WeeklyPlan;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WeeklyPlanRepository implements PanacheRepository<WeeklyPlan> {

    public List<WeeklyPlan> listByUserId(Long userId) {
        return list("user.id = ?1 order by weekStartDate desc, id", userId);
    }

    public Optional<WeeklyPlan> findByIdAndUserId(Long planId, Long userId) {
        return find("id = ?1 and user.id = ?2", planId, userId).firstResultOptional();
    }

    public Optional<WeeklyPlan> findByUserIdAndWeekStartDate(Long userId, LocalDate weekStartDate) {
        return find("user.id = ?1 and weekStartDate = ?2", userId, weekStartDate).firstResultOptional();
    }
}
