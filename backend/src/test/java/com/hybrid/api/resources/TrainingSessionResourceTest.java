package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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
import com.hybrid.persistence.repository.SportRepository;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class TrainingSessionResourceTest {

    @InjectMock
    TrainingSessionRepository trainingSessionRepository;

    @InjectMock
    WeeklyPlanRepository weeklyPlanRepository;

    @InjectMock
    SportRepository sportRepository;

    @BeforeEach
    void resetRepositoryMocks() {
        reset(trainingSessionRepository, weeklyPlanRepository, sportRepository);
    }

    @Test
    void createsManualSession() {
        when(weeklyPlanRepository.findByIdOptional(3L))
                .thenReturn(Optional.of(weeklyPlan(3L, LocalDate.parse("2026-12-21"))));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport(5L)));
        doAnswer(invocation -> {
            TrainingSession session = invocation.getArgument(0);
            session.id = 12L;
            return null;
        }).when(trainingSessionRepository).persist(any(TrainingSession.class));

        given()
                .contentType(ContentType.JSON)
                .body(sessionRequest())
                .when().post("/api/training-sessions")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", endsWith("/api/training-sessions/12"))
                .body("id", is(12))
                .body("source", is("MANUAL"))
                .body("status", is("PLANNED"))
                .body("plannedDurationMin", is(40))
                .body("plannedRpe", is(6));

        verify(trainingSessionRepository).persist(any(TrainingSession.class));
    }

    @Test
    void returnsNotFoundWhenCreatingSessionForMissingPlan() {
        when(weeklyPlanRepository.findByIdOptional(3L)).thenReturn(Optional.empty());
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport(5L)));

        given()
                .contentType(ContentType.JSON)
                .body(sessionRequest())
                .when().post("/api/training-sessions")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void updatesSessionWithoutChangingStatusOrSource() {
        TrainingSession session = session(12L, SessionStatus.SKIPPED, SessionSource.GENERATED);
        when(trainingSessionRepository.findByIdOptional(12L)).thenReturn(Optional.of(session));
        when(weeklyPlanRepository.findByIdOptional(3L))
                .thenReturn(Optional.of(weeklyPlan(3L, LocalDate.parse("2026-12-21"))));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport(5L)));

        given()
                .contentType(ContentType.JSON)
                .body(sessionRequest())
                .when().put("/api/training-sessions/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("status", is("SKIPPED"))
                .body("source", is("GENERATED"))
                .body("plannedDurationMin", is(40))
                .body("plannedRpe", is(6));
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingSession() {
        when(trainingSessionRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body(sessionRequest())
                .when().put("/api/training-sessions/404")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void deletesSession() {
        TrainingSession session = session(12L, SessionStatus.PLANNED, SessionSource.MANUAL);
        when(trainingSessionRepository.findByIdOptional(12L)).thenReturn(Optional.of(session));

        given()
                .when().delete("/api/training-sessions/12")
                .then()
                .statusCode(Response.Status.NO_CONTENT.getStatusCode());

        verify(trainingSessionRepository).delete(session);
    }

    @Test
    void getsSessionStatus() {
        when(trainingSessionRepository.findByIdOptional(12L))
                .thenReturn(Optional.of(session(12L, SessionStatus.COMPLETED, SessionSource.MANUAL)));

        given()
                .when().get("/api/training-sessions/12/status")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("status", is("COMPLETED"));
    }

    @Test
    void updatesSessionStatus() {
        TrainingSession session = session(12L, SessionStatus.PLANNED, SessionSource.MANUAL);
        when(trainingSessionRepository.findByIdOptional(12L)).thenReturn(Optional.of(session));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"status":"COMPLETED"}
                        """)
                .when().put("/api/training-sessions/12/status")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("status", is("COMPLETED"));
    }

    @Test
    void rejectsInvalidSessionInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weeklyPlanId":3,"sportId":5,"scheduledDate":"2026-12-24","plannedDurationMin":40,"plannedRpe":11}
                        """)
                .when().post("/api/training-sessions")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    @Test
    void rejectsSessionDateOutsidePlanWeekOnCreateAndUpdate() {
        when(weeklyPlanRepository.findByIdOptional(3L))
                .thenReturn(Optional.of(weeklyPlan(3L, LocalDate.parse("2026-12-21"))));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport(5L)));

        String outOfWeekRequest = """
                {"weeklyPlanId":3,"sportId":5,"scheduledDate":"2026-12-28","sessionType":"Endurance","plannedDurationMin":40,"plannedRpe":6}
                """;

        given()
                .contentType(ContentType.JSON)
                .body(outOfWeekRequest)
                .when().post("/api/training-sessions")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());

        TrainingSession existingSession = session(12L, SessionStatus.PLANNED, SessionSource.MANUAL);
        when(trainingSessionRepository.findByIdOptional(12L)).thenReturn(Optional.of(existingSession));

        given()
                .contentType(ContentType.JSON)
                .body(outOfWeekRequest)
                .when().put("/api/training-sessions/12")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());

        assertEquals(
                LocalDate.parse("2026-12-24"),
                existingSession.scheduledDate);
    }

    private static String sessionRequest() {
        return """
                {"weeklyPlanId":3,"sportId":5,"scheduledDate":"2026-12-24","sessionType":"Endurance","plannedDurationMin":40,"plannedRpe":6}
                """;
    }

    private static TrainingSession session(Long id, SessionStatus status, SessionSource source) {
        TrainingSession session = new TrainingSession(
                weeklyPlan(3L, LocalDate.parse("2026-12-21")),
                sport(5L),
                LocalDate.parse("2026-12-24"),
                "Endurance",
                source,
                status,
                (short) 30,
                (short) 5,
                null,
                null);
        session.id = id;
        return session;
    }

    private static WeeklyPlan weeklyPlan(Long id, LocalDate weekStartDate) {
        AppUser user = new AppUser("user-" + id + "@example.com", "User");
        user.id = 1L;
        WeeklyPlan weeklyPlan = new WeeklyPlan(user, weekStartDate, WeeklyPlanStatus.DRAFT, null, null);
        weeklyPlan.id = id;
        return weeklyPlan;
    }

    private static Sport sport(Long id) {
        Sport sport = new Sport("sport-" + id, "Sport " + id);
        sport.id = id;
        return sport;
    }
}
