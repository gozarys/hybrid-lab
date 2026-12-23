package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.TrainingSessionResponse;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/users/{userId}/weekly-plans/{planId}/sessions")
@Produces(MediaType.APPLICATION_JSON)
public class WeeklyPlanSessionResource {

    private final WeeklyPlanRepository weeklyPlanRepository;
    private final TrainingSessionRepository trainingSessionRepository;

    @Inject
    public WeeklyPlanSessionResource(
            WeeklyPlanRepository weeklyPlanRepository,
            TrainingSessionRepository trainingSessionRepository) {
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.trainingSessionRepository = trainingSessionRepository;
    }

    @GET
    public Response list(
            @PathParam("userId") Long userId,
            @PathParam("planId") Long planId) {
        if (weeklyPlanRepository.findByIdAndUserId(planId, userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<TrainingSessionResponse> sessions = trainingSessionRepository.listByWeeklyPlanId(planId).stream()
                .map(TrainingSessionResponse::from)
                .toList();
        return Response.ok(sessions).build();
    }

    @GET
    @Path("/{sessionId}")
    public Response getById(
            @PathParam("userId") Long userId,
            @PathParam("planId") Long planId,
            @PathParam("sessionId") Long sessionId) {
        return trainingSessionRepository.findByIdAndWeeklyPlanAndUser(sessionId, planId, userId)
                .map(session -> Response.ok(TrainingSessionResponse.from(session)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
