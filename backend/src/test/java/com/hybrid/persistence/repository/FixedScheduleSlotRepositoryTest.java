package com.hybrid.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.entity.Sport;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class FixedScheduleSlotRepositoryTest {

    @Inject
    AppUserRepository appUserRepository;

    @Inject
    FixedScheduleSlotRepository fixedScheduleSlotRepository;

    @Inject
    SportRepository sportRepository;

    @Test
    @TestTransaction
    void listsAndFindsSlotsWithinTheirOwningUser() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        AppUser firstUser = user("first-" + suffix + "@example.com");
        AppUser secondUser = user("second-" + suffix + "@example.com");
        appUserRepository.persist(firstUser);
        appUserRepository.persist(secondUser);

        Sport sport = new Sport("test-" + suffix, "Test sport");
        sportRepository.persist(sport);

        FixedScheduleSlot laterDay = slot(firstUser, sport, (short) 5);
        FixedScheduleSlot earlierDay = slot(firstUser, sport, (short) 2);
        FixedScheduleSlot otherUserSlot = slot(secondUser, sport, (short) 1);
        fixedScheduleSlotRepository.persist(laterDay);
        fixedScheduleSlotRepository.persist(earlierDay);
        fixedScheduleSlotRepository.persist(otherUserSlot);

        var userSlots = fixedScheduleSlotRepository.listByUserId(firstUser.id);
        assertEquals(2, userSlots.size());
        assertEquals(earlierDay.id, userSlots.get(0).id);
        assertEquals(laterDay.id, userSlots.get(1).id);
        assertTrue(fixedScheduleSlotRepository.findByIdAndUserId(earlierDay.id, firstUser.id).isPresent());
        assertFalse(fixedScheduleSlotRepository.findByIdAndUserId(earlierDay.id, secondUser.id).isPresent());
    }

    private static AppUser user(String email) {
        return new AppUser(email, "Test user");
    }

    private static FixedScheduleSlot slot(AppUser user, Sport sport, Short dayOfWeek) {
        return new FixedScheduleSlot(user, sport, dayOfWeek, (short) 45, (short) 5, true);
    }
}
