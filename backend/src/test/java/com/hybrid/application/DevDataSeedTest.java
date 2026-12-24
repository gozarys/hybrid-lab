package com.hybrid.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.hybrid.DevDataTestProfile;
import com.hybrid.persistence.entity.TrainingSession;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@QuarkusTest
@TestProfile(DevDataTestProfile.class)
class DevDataSeedTest {

    @Inject
    EntityManager entityManager;

    @Test
    void loadsDemoUserProfileSportsPlanSlotsAndSessions() {
        assertEquals(1L, count("AppUser"));
        assertEquals(1L, count("AthleteProfile"));
        assertEquals(4L, count("Sport"));
        assertEquals(1L, count("WeeklyPlan"));
        assertEquals(4L, count("FixedScheduleSlot"));
        assertEquals(4L, count("TrainingSession"));

        Map<String, TrainingSession> sessionsBySport = entityManager.createQuery(
                        "select session from TrainingSession session join fetch session.sport",
                        TrainingSession.class)
                .getResultList()
                .stream()
                .collect(Collectors.toMap(session -> session.sport.name, Function.identity()));

        assertEquals((short) 7, sessionsBySport.get("Escalade").plannedRpe);
        assertEquals((short) 7, sessionsBySport.get("Escalade").sport.typicalRpe);
        assertEquals((short) 3, sessionsBySport.get("Escalade").sport.upperBodyLoad);
        assertEquals((short) 8, sessionsBySport.get("Course à pied").plannedRpe);
        assertEquals((short) 3, sessionsBySport.get("Course à pied").sport.cardioLoad);
        assertEquals((short) 3, sessionsBySport.get("Course à pied").sport.lowerBodyLoad);
        assertEquals((short) 6, sessionsBySport.get("Badminton").plannedRpe);
        assertEquals((short) 3, sessionsBySport.get("Badminton").sport.neuromuscularLoad);
        assertEquals((short) 7, sessionsBySport.get("Boxe").plannedRpe);
        assertEquals((short) 2, sessionsBySport.get("Boxe").sport.coreLoad);
    }

    private long count(String entityName) {
        return entityManager.createQuery("select count(entity) from " + entityName + " entity", Long.class)
                .getSingleResult();
    }

}
