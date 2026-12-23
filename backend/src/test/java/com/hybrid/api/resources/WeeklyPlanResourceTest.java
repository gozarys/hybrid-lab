package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.application.WeeklyPlanService;
import com.hybrid.application.exception.DuplicateWeeklyPlanException;
import com.hybrid.domain.enums.WeeklyPlanStatus;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.WeeklyPlan;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class WeeklyPlanResourceTest {

    @InjectMock
    AppUserRepository appUserRepository;

    @InjectMock
    WeeklyPlanRepository weeklyPlanRepository;

    @InjectMock
    WeeklyPlanService weeklyPlanService;

    @BeforeEach
    void resetRepositoryMocks() {
        reset(appUserRepository, weeklyPlanRepository, weeklyPlanService);
    }

    @Test
    void createsDraftPlanForUser() {
        LocalDate weekStartDate = LocalDate.parse("2026-12-21");
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(weeklyPlanService.create(any(AppUser.class), eq(weekStartDate)))
                .thenReturn(plan(12L, 7L, weekStartDate));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weekStartDate":"2026-12-21"}
                        """)
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", endsWith(collectionPath() + "/12"))
                .body("id", is(12))
                .body("userId", is(7))
                .body("weekStartDate", is("2026-12-21"))
                .body("status", is("DRAFT"));
    }

    @Test
    void returnsConflictWhenUserAlreadyHasPlanForWeek() {
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(weeklyPlanService.create(any(AppUser.class), any(LocalDate.class)))
                .thenThrow(new DuplicateWeeklyPlanException(new RuntimeException()));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weekStartDate":"2026-12-21"}
                        """)
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.CONFLICT.getStatusCode());
    }

    @Test
    void listsPlansForUser() {
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(weeklyPlanRepository.listByUserId(7L)).thenReturn(List.of(
                plan(12L, 7L, LocalDate.parse("2026-12-21")),
                plan(11L, 7L, LocalDate.parse("2026-12-14"))));

        given()
                .when().get(collectionPath())
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("size()", is(2))
                .body("[0].id", is(12))
                .body("[1].id", is(11));
    }

    @Test
    void returnsNotFoundWhenListingPlansForMissingUser() {
        when(appUserRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .when().get("/api/users/404/weekly-plans")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getsPlanOnlyForItsOwner() {
        when(weeklyPlanRepository.findByIdAndUserId(12L, 7L))
                .thenReturn(Optional.of(plan(12L, 7L, LocalDate.parse("2026-12-21"))));

        given()
                .when().get(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("userId", is(7))
                .body("weekStartDate", is("2026-12-21"));

        when(weeklyPlanRepository.findByIdAndUserId(12L, 8L)).thenReturn(Optional.empty());
        given()
                .when().get("/api/users/8/weekly-plans/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getsOrCreatesPlanByWeek() {
        LocalDate weekStartDate = LocalDate.parse("2026-12-21");
        AppUser user = user(7L);
        WeeklyPlan plan = plan(12L, 7L, weekStartDate);
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user));
        when(weeklyPlanService.ensure(any(AppUser.class), eq(weekStartDate)))
                .thenReturn(new WeeklyPlanService.EnsureResult(plan, false));

        given()
                .when().put(collectionPath() + "/by-week/2026-12-21")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("id", is(12))
                .body("weekStartDate", is("2026-12-21"));

        when(weeklyPlanService.ensure(any(AppUser.class), eq(weekStartDate)))
                .thenReturn(new WeeklyPlanService.EnsureResult(plan, true));
        given()
                .when().put(collectionPath() + "/by-week/2026-12-21")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", endsWith("/by-week/2026-12-21"))
                .body("id", is(12));

        verify(weeklyPlanService, times(2))
                .ensure(any(AppUser.class), eq(weekStartDate));
    }

    @Test
    void returnsNotFoundWhenEnsuringPlanForMissingUser() {
        when(appUserRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .when().put("/api/users/404/weekly-plans/by-week/2026-12-21")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());

        verify(weeklyPlanService, never())
                .ensure(any(AppUser.class), any(LocalDate.class));
    }

    @Test
    void updatesPlanStateWithoutChangingItsWeek() {
        WeeklyPlan plan = plan(12L, 7L, LocalDate.parse("2026-12-21"));
        when(weeklyPlanRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.of(plan));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"status":"ACTIVE","fatigueLevel":3,"adaptationNote":"Stable"}
                        """)
                .when().put(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("status", is("ACTIVE"))
                .body("fatigueLevel", is(3))
                .body("adaptationNote", is("Stable"))
                .body("weekStartDate", is("2026-12-21"));
    }

    @Test
    void rejectsInvalidPlanInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weekStartDate":"2026-12-21"}
                        """)
                .when().put(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    private static String collectionPath() {
        return "/api/users/7/weekly-plans";
    }

    private static AppUser user(Long id) {
        AppUser user = new AppUser("user-" + id + "@example.com", "User");
        user.id = id;
        return user;
    }

    private static WeeklyPlan plan(Long id, Long userId, LocalDate weekStartDate) {
        WeeklyPlan plan = new WeeklyPlan(user(userId), weekStartDate, WeeklyPlanStatus.DRAFT, null, null);
        plan.id = id;
        return plan;
    }
}
