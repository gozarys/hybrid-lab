package com.hybrid.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.entity.Sport;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.FixedScheduleSlotRepository;
import com.hybrid.persistence.repository.SportRepository;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class WeeklyPlanProvisioningIntegrationTest {

    @Inject
    AppUserRepository appUserRepository;

    @Inject
    FixedScheduleSlotRepository fixedScheduleSlotRepository;

    @Inject
    SportRepository sportRepository;

    @Inject
    TrainingSessionRepository trainingSessionRepository;

    @Inject
    WeeklyPlanRepository weeklyPlanRepository;

    @Inject
    WeeklyPlanService weeklyPlanService;

    @Test
    @TestTransaction
    void createsPlanFromOnlyOwnersActiveSlotsAndLeavesExistingPlanUntouched() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        AppUser owner = new AppUser("owner-" + suffix + "@example.com", "Owner");
        AppUser otherUser = new AppUser("other-" + suffix + "@example.com", "Other");
        appUserRepository.persist(owner);
        appUserRepository.persist(otherUser);

        Sport kickboxing = new Sport("kickboxing-" + suffix, "Kickboxing");
        Sport running = new Sport("running-" + suffix, "Running");
        sportRepository.persist(kickboxing);
        sportRepository.persist(running);

        fixedScheduleSlotRepository.persist(new FixedScheduleSlot(
                owner, kickboxing, (short) 1, (short) 60, (short) 7, true));
        fixedScheduleSlotRepository.persist(new FixedScheduleSlot(
                owner, running, (short) 4, (short) 45, (short) 5, true));
        fixedScheduleSlotRepository.persist(new FixedScheduleSlot(
                owner, running, (short) 5, (short) 30, (short) 3, false));
        fixedScheduleSlotRepository.persist(new FixedScheduleSlot(
                otherUser, running, (short) 3, (short) 50, (short) 6, true));

        LocalDate weekStartDate = LocalDate.parse("2026-12-23");
        WeeklyPlanService.EnsureResult created = weeklyPlanService.ensure(owner, weekStartDate);

        assertTrue(created.created());
        assertEquals(WeeklyPlanStatus.DRAFT, created.plan().status);
        var ownerSessions = trainingSessionRepository.listByWeeklyPlanId(created.plan().id);
        assertEquals(2, ownerSessions.size());
        assertEquals(LocalDate.parse("2026-12-24"), ownerSessions.get(0).scheduledDate);
        assertEquals(running.id, ownerSessions.get(0).sport.id);
        assertEquals(SessionSource.FIXED, ownerSessions.get(0).source);
        assertEquals(SessionStatus.PLANNED, ownerSessions.get(0).status);
        assertEquals((short) 45, ownerSessions.get(0).plannedDurationMin);
        assertEquals((short) 5, ownerSessions.get(0).plannedRpe);
        assertNull(ownerSessions.get(0).actualDurationMin);
        assertNull(ownerSessions.get(0).actualRpe);
        assertEquals(LocalDate.parse("2026-12-28"), ownerSessions.get(1).scheduledDate);

        created.plan().status = WeeklyPlanStatus.ACTIVE;
        WeeklyPlanService.EnsureResult existing = weeklyPlanService.ensure(owner, weekStartDate);

        assertFalse(existing.created());
        assertEquals(created.plan().id, existing.plan().id);
        assertEquals(WeeklyPlanStatus.ACTIVE, existing.plan().status);
        assertEquals(2, trainingSessionRepository.listByWeeklyPlanId(existing.plan().id).size());
        assertEquals(1, weeklyPlanRepository.listByUserId(owner.id).size());

        WeeklyPlanService.EnsureResult otherUserPlan = weeklyPlanService.ensure(otherUser, weekStartDate);
        assertTrue(otherUserPlan.created());
        var otherUserSessions = trainingSessionRepository.listByWeeklyPlanId(otherUserPlan.plan().id);
        assertEquals(1, otherUserSessions.size());
        assertEquals(running.id, otherUserSessions.getFirst().sport.id);
        assertNotNull(otherUserPlan.plan().id);
    }
}
