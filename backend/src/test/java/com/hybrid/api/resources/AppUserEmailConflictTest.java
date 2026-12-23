package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class AppUserEmailConflictTest {

    @Test
    void returnsConflictWhenCreatingUserWithExistingEmail() {
        String email = uniqueEmail();
        createUser(email, "First User");

        given()
                .contentType(ContentType.JSON)
                .body(userRequest(email, "Duplicate User"))
                .when().post("/api/users")
                .then()
                .statusCode(Response.Status.CONFLICT.getStatusCode());
    }

    @Test
    void returnsConflictWhenUpdatingUserToExistingEmail() {
        String existingEmail = uniqueEmail();
        String currentEmail = uniqueEmail();
        createUser(existingEmail, "Existing User");
        int userId = createUser(currentEmail, "User To Update");

        given()
                .contentType(ContentType.JSON)
                .body(userRequest(existingEmail, "Updated User"))
                .when().put("/api/users/" + userId)
                .then()
                .statusCode(Response.Status.CONFLICT.getStatusCode());

        given()
                .when().get("/api/users/" + userId)
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("email", is(currentEmail));
    }

    private static int createUser(String email, String displayName) {
        return given()
                .contentType(ContentType.JSON)
                .body(userRequest(email, displayName))
                .when().post("/api/users")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .extract()
                .path("id");
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private static String userRequest(String email, String displayName) {
        return """
                {"email":"%s","displayName":"%s"}
                """.formatted(email, displayName);
    }
}
