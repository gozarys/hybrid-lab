package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.domain.enums.ExperienceLevel;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.AthleteProfile;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.AthleteProfileRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class AthleteProfileResourceTest {

    @InjectMock
    AppUserRepository appUserRepository;

    @InjectMock
    AthleteProfileRepository athleteProfileRepository;

    @BeforeEach
    void resetRepositoryMocks() {
        reset(appUserRepository, athleteProfileRepository);
    }

    @Test
    void createsProfileForUserAndReturnsLocation() {
        AppUser user = user(7L);
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user));
        when(athleteProfileRepository.findByIdOptional(7L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","primaryGoal":"Endurance","availableDaysMask":31}
                        """)
                .when().post("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", endsWith("/api/users/7/athlete-profile"))
                .body("userId", is(7))
                .body("experienceLevel", is("BEGINNER"))
                .body("primaryGoal", is("Endurance"))
                .body("availableDaysMask", is(31));

        verify(athleteProfileRepository).persist(any(AthleteProfile.class));
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() {
        when(appUserRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","availableDaysMask":31}
                        """)
                .when().post("/api/users/404/athlete-profile")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void returnsConflictWhenProfileAlreadyExists() {
        when(appUserRepository.findByIdOptional(7L)).thenReturn(Optional.of(user(7L)));
        when(athleteProfileRepository.findByIdOptional(7L))
                .thenReturn(Optional.of(new AthleteProfile(
                        user(7L), ExperienceLevel.BEGINNER, null, (short) 31)));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","availableDaysMask":31}
                        """)
                .when().post("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.CONFLICT.getStatusCode());
    }

    @Test
    void rejectsInvalidProfileInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","availableDaysMask":128}
                        """)
                .when().post("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    @Test
    void getsProfileByUserId() {
        when(athleteProfileRepository.findByIdOptional(7L))
                .thenReturn(Optional.of(new AthleteProfile(
                        user(7L), ExperienceLevel.BEGINNER, "Endurance", (short) 31)));

        given()
                .when().get("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("userId", is(7))
                .body("experienceLevel", is("BEGINNER"))
                .body("primaryGoal", is("Endurance"))
                .body("availableDaysMask", is(31));
    }

    @Test
    void updatesExistingProfile() {
        AthleteProfile profile = new AthleteProfile(
                user(7L), ExperienceLevel.BEGINNER, "Strength", (short) 15);
        when(athleteProfileRepository.findByIdOptional(7L)).thenReturn(Optional.of(profile));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"INTERMEDIATE","primaryGoal":"Endurance","availableDaysMask":31}
                        """)
                .when().put("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("userId", is(7))
                .body("experienceLevel", is("INTERMEDIATE"))
                .body("primaryGoal", is("Endurance"))
                .body("availableDaysMask", is(31));

        verify(athleteProfileRepository).findByIdOptional(7L);
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingProfile() {
        when(athleteProfileRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","availableDaysMask":31}
                        """)
                .when().put("/api/users/404/athlete-profile")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void rejectsInvalidUpdateInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"experienceLevel":"BEGINNER","availableDaysMask":128}
                        """)
                .when().put("/api/users/7/athlete-profile")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    private static AppUser user(Long id) {
        AppUser user = new AppUser("alex@example.com", "Alex");
        user.id = id;
        return user;
    }
}
