package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class WeeklyPlanConflictIntegrationTest {

    @Test
    void returnsConflictWhenCreatingTheSameWeekTwice() {
        String email = "weekly-plan-" + UUID.randomUUID() + "@example.com";
        int userId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s","displayName":"Weekly Plan User"}
                        """.formatted(email))
                .when().post("/api/users")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .extract()
                .path("id");
        String plansPath = "/api/users/" + userId + "/weekly-plans";

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weekStartDate":"2026-12-21"}
                        """)
                .when().post(plansPath)
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode());

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"weekStartDate":"2026-12-21"}
                        """)
                .when().post(plansPath)
                .then()
                .statusCode(Response.Status.CONFLICT.getStatusCode());
    }
}
