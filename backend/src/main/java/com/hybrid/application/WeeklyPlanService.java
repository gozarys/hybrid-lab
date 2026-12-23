package com.hybrid.application;

import java.time.LocalDate;

import com.hybrid.application.exception.DuplicateWeeklyPlanException;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.WeeklyPlan;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class WeeklyPlanService {

    private static final String USER_WEEK_UNIQUE_CONSTRAINT = "uk_weekly_plans_user_week";

    private final WeeklyPlanRepository weeklyPlanRepository;
    private final EntityManager entityManager;

    public WeeklyPlanService(WeeklyPlanRepository weeklyPlanRepository, EntityManager entityManager) {
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public WeeklyPlan create(AppUser user, LocalDate weekStartDate) {
        WeeklyPlan plan = new WeeklyPlan(
                user,
                weekStartDate,
                WeeklyPlanStatus.DRAFT,
                null,
                null);
        try {
            weeklyPlanRepository.persist(plan);
            entityManager.flush();
        } catch (RuntimeException exception) {
            translateDuplicateWeek(exception);
        }
        return plan;
    }

    private static void translateDuplicateWeek(RuntimeException exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                    && "23505".equals(violation.getSQLState())
                    && USER_WEEK_UNIQUE_CONSTRAINT.equals(violation.getConstraintName())) {
                throw new DuplicateWeeklyPlanException(exception);
            }
        }
        throw exception;
    }
}
