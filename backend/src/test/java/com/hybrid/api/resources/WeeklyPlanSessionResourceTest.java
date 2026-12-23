package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.Sport;
import com.hybrid.persistence.entity.TrainingSession;
import com.hybrid.persistence.entity.WeeklyPlan;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class WeeklyPlanSessionResourceTest {

    @InjectMock
    WeeklyPlanRepository weeklyPlanRepository;

    @InjectMock
    TrainingSessionRepository trainingSessionRepository;

    @BeforeEach
    void resetRepositoryMocks() {
        reset(weeklyPlanRepository, trainingSessionRepository);
    }

    @Test
    void listsSessionsForOwnedPlan() {
        when(weeklyPlanRepository.findByIdAndUserId(3L, 7L))
                .thenReturn(Optional.of(plan(3L, 7L)));
        when(trainingSessionRepository.listByWeeklyPlanId(3L))
                .thenReturn(List.of(session(12L, 3L, 5L)));

        given()
                .when().get(collectionPath())
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("size()", is(1))
                .body("[0].id", is(12))
                .body("[0].weeklyPlanId", is(3))
                .body("[0].sportId", is(5));
    }

    @Test
    void returnsNotFoundWhenListingSessionsForUnownedPlan() {
        when(weeklyPlanRepository.findByIdAndUserId(3L, 7L)).thenReturn(Optional.empty());

        given()
                .when().get(collectionPath())
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getsSessionOnlyWithinTheRequestedPlanAndUser() {
        when(trainingSessionRepository.findByIdAndWeeklyPlanAndUser(12L, 3L, 7L))
                .thenReturn(Optional.of(session(12L, 3L, 5L)));

        given()
                .when().get(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("id", is(12))
                .body("weeklyPlanId", is(3));

        when(trainingSessionRepository.findByIdAndWeeklyPlanAndUser(12L, 3L, 8L))
                .thenReturn(Optional.empty());
        given()
                .when().get("/api/users/8/weekly-plans/3/sessions/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    private static String collectionPath() {
        return "/api/users/7/weekly-plans/3/sessions";
    }

    private static WeeklyPlan plan(Long id, Long userId) {
        AppUser user = new AppUser("user-" + userId + "@example.com", "User");
        user.id = userId;
        WeeklyPlan plan = new WeeklyPlan(user, LocalDate.parse("2026-12-21"), WeeklyPlanStatus.DRAFT, null, null);
        plan.id = id;
        return plan;
    }

    private static TrainingSession session(Long id, Long planId, Long sportId) {
        Sport sport = new Sport("sport-" + sportId, "Sport " + sportId);
        sport.id = sportId;
        TrainingSession session = new TrainingSession(
                plan(planId, 7L),
                sport,
                LocalDate.parse("2026-12-24"),
                "Endurance",
                SessionSource.MANUAL,
                SessionStatus.PLANNED,
                (short) 40,
                (short) 6,
                null,
                null);
        session.id = id;
        return session;
    }
}
