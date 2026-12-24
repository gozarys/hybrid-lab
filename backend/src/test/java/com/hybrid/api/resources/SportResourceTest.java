package com.hybrid.api.resources;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hybrid.persistence.entity.Sport;
import com.hybrid.persistence.repository.SportRepository;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class SportResourceTest {

    @InjectMock
    SportRepository sportRepository;

    @BeforeEach
    void resetRepositoryMock() {
        reset(sportRepository);
    }

    @Test
    void listsSports() {
        when(sportRepository.listAll()).thenReturn(List.of(sport(5L, "RUNNING", "Running")));

        given()
                .when().get("/api/sports")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("size()", is(1))
                .body("[0].id", is(5))
                .body("[0].code", is("RUNNING"))
                .body("[0].name", is("Running"))
                .body("[0].typicalRpe", is(5))
                .body("[0].cardioLoad", is(0));
    }

    @Test
    void getsSportById() {
        when(sportRepository.findByIdOptional(5L))
                .thenReturn(Optional.of(sport(5L, "RUNNING", "Running")));

        given()
                .when().get("/api/sports/5")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .body("id", is(5))
                .body("code", is("RUNNING"));
    }

    @Test
    void returnsNotFoundForMissingSport() {
        when(sportRepository.findByIdOptional(404L)).thenReturn(Optional.empty());

        given()
                .when().get("/api/sports/404")
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    private static Sport sport(Long id, String code, String name) {
        Sport sport = new Sport(code, name);
        sport.id = id;
        return sport;
    }
}
