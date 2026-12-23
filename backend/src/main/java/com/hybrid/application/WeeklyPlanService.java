package com.hybrid.application;

import java.time.LocalDate;

import com.hybrid.application.exception.DuplicateWeeklyPlanException;
import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.entity.TrainingSession;
import com.hybrid.persistence.entity.WeeklyPlan;
import com.hybrid.persistence.repository.FixedScheduleSlotRepository;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class WeeklyPlanService {

    private static final String USER_WEEK_UNIQUE_CONSTRAINT = "uk_weekly_plans_user_week";

    private final WeeklyPlanRepository weeklyPlanRepository;
    private final FixedScheduleSlotRepository fixedScheduleSlotRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final EntityManager entityManager;

    public WeeklyPlanService(
            WeeklyPlanRepository weeklyPlanRepository,
            FixedScheduleSlotRepository fixedScheduleSlotRepository,
            TrainingSessionRepository trainingSessionRepository,
            EntityManager entityManager) {
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.fixedScheduleSlotRepository = fixedScheduleSlotRepository;
        this.trainingSessionRepository = trainingSessionRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public EnsureResult ensure(AppUser user, LocalDate weekStartDate) {
        AppUser lockedUser = entityManager.find(AppUser.class, user.id, LockModeType.PESSIMISTIC_WRITE);
        var existingPlan = weeklyPlanRepository.findByUserIdAndWeekStartDate(user.id, weekStartDate);
        if (existingPlan.isPresent()) {
            return new EnsureResult(existingPlan.get(), false);
        }

        WeeklyPlan plan = new WeeklyPlan(
                lockedUser,
                weekStartDate,
                WeeklyPlanStatus.DRAFT,
                null,
                null);
        weeklyPlanRepository.persist(plan);

        for (FixedScheduleSlot slot : fixedScheduleSlotRepository.listActiveByUserId(user.id)) {
            LocalDate scheduledDate = dateForSlot(weekStartDate, slot.dayOfWeek);
            trainingSessionRepository.persist(new TrainingSession(
                    plan,
                    slot.sport,
                    scheduledDate,
                    null,
                    SessionSource.FIXED,
                    SessionStatus.PLANNED,
                    slot.defaultDurationMin,
                    slot.defaultRpe,
                    null,
                    null));
        }

        return new EnsureResult(plan, true);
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

    private static LocalDate dateForSlot(LocalDate weekStartDate, Short dayOfWeek) {
        int daysUntilSlot = Math.floorMod(dayOfWeek - weekStartDate.getDayOfWeek().getValue(), 7);
        return weekStartDate.plusDays(daysUntilSlot);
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

    public record EnsureResult(WeeklyPlan plan, boolean created) {
    }
}
