package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.entity.Sport;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.FixedScheduleSlotRepository;
import com.hybrid.persistence.repository.SportRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class FixedScheduleSlotResourceTest {

    @InjectMock
    AppUserRepository appUserRepository;

    @InjectMock
    FixedScheduleSlotRepository fixedScheduleSlotRepository;

    @InjectMock
    SportRepository sportRepository;

    @BeforeEach
    void resetRepositoryMocks() {
        reset(appUserRepository, fixedScheduleSlotRepository, sportRepository);
    }

    @Test
    void createsFixedScheduleSlot() {
        Sport sport = sport(5L);
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport));
        doAnswer(invocation -> {
            FixedScheduleSlot slot = invocation.getArgument(0);
            slot.id = 12L;
            return null;
        }).when(fixedScheduleSlotRepository).persist(any(FixedScheduleSlot.class));

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", endsWith(collectionPath() + "/12"))
                .body("id", is(12))
                .body("userId", is(7))
                .body("sportId", is(5))
                .body("dayOfWeek", is(1))
                .body("defaultDurationMin", is(60))
                .body("defaultRpe", is(7))
                .body("isActive", is(true));

        verify(fixedScheduleSlotRepository).persist(any(FixedScheduleSlot.class));
    }

    @Test
    void returnsNotFoundWhenCreatingSlotForMissingUserOrSport() {
        Sport sport = sport(5L);
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.empty());
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport));

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());

        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void listsOnlySlotsForTheRequestedUser() {
        FixedScheduleSlot firstSlot = slot(12L, 7L, 5L);
        FixedScheduleSlot secondSlot = slot(13L, 7L, 6L);
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(fixedScheduleSlotRepository.listByUserId(7L))
                .thenReturn(List.of(firstSlot, secondSlot));

        given()
                .when().get(collectionPath())
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("size()", is(2))
                .body("[0].id", is(12))
                .body("[1].id", is(13));

        verify(fixedScheduleSlotRepository).listByUserId(7L);
    }

    @Test
    void returnsNotFoundWhenListingSlotsForMissingUser() {
        when(appUserRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .when().get("/api/users/404/fixed-schedule-slots")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getsSlotOnlyForItsOwner() {
        FixedScheduleSlot slot = slot(12L, 7L, 5L);
        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L))
                .thenReturn(Optional.of(slot));

        given()
                .when().get(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("id", is(12))
                .body("userId", is(7));

        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 8L)).thenReturn(Optional.empty());

        given()
                .when().get("/api/users/8/fixed-schedule-slots/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void updatesOwnedSlot() {
        FixedScheduleSlot slot = slot(12L, 7L, 5L);
        Sport sport = sport(5L);
        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.of(slot));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.of(sport));

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().put(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("dayOfWeek", is(1))
                .body("defaultDurationMin", is(60))
                .body("defaultRpe", is(7))
                .body("isActive", is(true));
    }

    @Test
    void returnsNotFoundWhenUpdatingSlotOwnedByAnotherUserOrMissingSport() {
        FixedScheduleSlot slot = slot(12L, 7L, 5L);
        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().put(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());

        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L))
                .thenReturn(Optional.of(slot));
        when(sportRepository.findByIdOptional(5L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body(slotRequest())
                .when().put(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void deletesOwnedSlot() {
        FixedScheduleSlot slot = slot(12L, 7L, 5L);
        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.of(slot));

        given()
                .when().delete(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.NO_CONTENT.getStatusCode());

        verify(fixedScheduleSlotRepository).delete(slot);
    }

    @Test
    void returnsNotFoundWhenDeletingSlotOwnedByAnotherUser() {
        when(fixedScheduleSlotRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.empty());

        given()
                .when().delete(collectionPath() + "/12")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void rejectsInvalidSlotInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"sportId":5,"dayOfWeek":8,"defaultDurationMin":0,"defaultRpe":11,"isActive":true}
                        """)
                .when().post(collectionPath())
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    private static String collectionPath() {
        return "/api/users/7/fixed-schedule-slots";
    }

    private static String slotRequest() {
        return """
                {"sportId":5,"dayOfWeek":1,"defaultDurationMin":60,"defaultRpe":7,"isActive":true}
                """;
    }

    private static AppUser user(Long id) {
        AppUser user = new AppUser("user@example.com", "User");
        user.id = id;
        return user;
    }

    private static Sport sport(Long id) {
        Sport sport = new Sport("sport-" + id, "Sport " + id);
        sport.id = id;
        return sport;
    }

    private static FixedScheduleSlot slot(Long id, Long userId, Long sportId) {
        FixedScheduleSlot slot = new FixedScheduleSlot(
                user(userId),
                sport(sportId),
                (short) 2,
                (short) 45,
                (short) 5,
                false);
        slot.id = id;
        return slot;
    }
}
