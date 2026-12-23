package com.hybrid.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.Sport;
import com.hybrid.persistence.entity.TrainingSession;
import com.hybrid.persistence.entity.WeeklyPlan;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class WeekViewRepositoryTest {

    @Inject
    AppUserRepository appUserRepository;

    @Inject
    SportRepository sportRepository;

    @Inject
    WeeklyPlanRepository weeklyPlanRepository;

    @Inject
    TrainingSessionRepository trainingSessionRepository;

    @Test
    @TestTransaction
    void queriesPlansAndSessionsByOwnerAndWeek() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        AppUser owner = new AppUser("owner-" + suffix + "@example.com", "Owner");
        AppUser otherUser = new AppUser("other-" + suffix + "@example.com", "Other");
        appUserRepository.persist(owner);
        appUserRepository.persist(otherUser);

        Sport sport = new Sport("sport-" + suffix, "Test sport");
        sportRepository.persist(sport);

        WeeklyPlan currentPlan = new WeeklyPlan(
                owner, LocalDate.parse("2026-12-21"), WeeklyPlanStatus.DRAFT, null, null);
        WeeklyPlan previousPlan = new WeeklyPlan(
                owner, LocalDate.parse("2026-12-14"), WeeklyPlanStatus.COMPLETED, null, null);
        WeeklyPlan otherUsersPlan = new WeeklyPlan(
                otherUser, LocalDate.parse("2026-12-21"), WeeklyPlanStatus.DRAFT, null, null);
        weeklyPlanRepository.persist(currentPlan);
        weeklyPlanRepository.persist(previousPlan);
        weeklyPlanRepository.persist(otherUsersPlan);

        TrainingSession session = new TrainingSession(
                currentPlan,
                sport,
                LocalDate.parse("2026-12-24"),
                "Endurance",
                SessionSource.MANUAL,
                SessionStatus.PLANNED,
                (short) 40,
                (short) 6,
                null,
                null);
        trainingSessionRepository.persist(session);

        var plans = weeklyPlanRepository.listByUserId(owner.id);
        assertEquals(2, plans.size());
        assertEquals(currentPlan.id, plans.get(0).id);
        assertEquals(previousPlan.id, plans.get(1).id);
        assertTrue(weeklyPlanRepository.findByIdAndUserId(currentPlan.id, owner.id).isPresent());
        assertFalse(weeklyPlanRepository.findByIdAndUserId(currentPlan.id, otherUser.id).isPresent());

        var sessions = trainingSessionRepository.listByWeeklyPlanId(currentPlan.id);
        assertEquals(1, sessions.size());
        assertEquals(session.id, sessions.get(0).id);
        assertTrue(trainingSessionRepository
                .findByIdAndWeeklyPlanAndUser(session.id, currentPlan.id, owner.id).isPresent());
        assertFalse(trainingSessionRepository
                .findByIdAndWeeklyPlanAndUser(session.id, currentPlan.id, otherUser.id).isPresent());
    }
}
