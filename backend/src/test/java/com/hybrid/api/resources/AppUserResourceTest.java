package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.repository.AppUserRepository;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class AppUserResourceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    @InjectMock
    AppUserRepository appUserRepository;

    @BeforeEach
    void resetRepositoryMock() {
        reset(appUserRepository);
    }

    @Test
    void listsUsers() {
        when(appUserRepository.listAll()).thenReturn(List.of(user(1L, "alex@example.com", "Alex")));

        given()
                .when().get("/api/users")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("size()", is(1))
                .body("[0].id", is(1))
                .body("[0].email", is("alex@example.com"))
                .body("[0].displayName", is("Alex"));
    }

    @Test
    void getsUserById() {
        when(appUserRepository.findByIdOptional(1L))
                .thenReturn(Optional.of(user(1L, "alex@example.com", "Alex")));

        given()
                .when().get("/api/users/1")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("id", is(1))
                .body("createdAt", is(CREATED_AT.toString()));
    }

    @Test
    void returnsNotFoundForMissingUser() {
        when(appUserRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .when().get("/api/users/404")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void createsUserAndReturnsLocation() {
        doAnswer(invocation -> {
            AppUser persistedUser = invocation.getArgument(0);
            persistedUser.id = 7L;
            persistedUser.createdAt = CREATED_AT;
            return null;
        }).when(appUserRepository).persist(any(AppUser.class));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"new@example.com","displayName":"New User"}
                        """)
                .when().post("/api/users")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .header("Location", org.hamcrest.Matchers.endsWith("/api/users/7"))
                .body("id", is(7))
                .body("email", is("new@example.com"))
                .body("displayName", is("New User"));

        verify(appUserRepository).persist(any(AppUser.class));
    }

    @Test
    void updatesUser() {
        AppUser user = user(1L, "old@example.com", "Old Name");
        when(appUserRepository.findByIdOptional(1L)).thenReturn(Optional.of(user));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"updated@example.com","displayName":"Updated Name"}
                        """)
                .when().put("/api/users/1")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("email", is("updated@example.com"))
                .body("displayName", is("Updated Name"));
    }

    @Test
    void deletesUser() {
        AppUser user = user(1L, "alex@example.com", "Alex");
        when(appUserRepository.findByIdOptional(1L)).thenReturn(Optional.of(user));

        given()
                .when().delete("/api/users/1")
                .then()
                .statusCode(Response.Status.NO_CONTENT.getStatusCode());

        verify(appUserRepository).delete(user);
    }

    @Test
    void rejectsInvalidUserInput() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"not-an-email","displayName":""}
                        """)
                .when().post("/api/users")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    private static AppUser user(Long id, String email, String displayName) {
        AppUser user = new AppUser(email, displayName);
        user.id = id;
        user.createdAt = CREATED_AT;
        return user;
    }
}
