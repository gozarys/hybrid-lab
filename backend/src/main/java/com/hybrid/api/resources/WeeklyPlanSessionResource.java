package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.TrainingSessionResponse;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/users/{userId}/weekly-plans/{planId}/sessions")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Séances d'un plan", description = "Consultation des séances associées à un plan hebdomadaire.")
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
    @Operation(summary = "Lister les séances d'un plan", description = "Retourne les séances du plan de l'utilisateur.")
    @APIResponse(
            responseCode = "200",
            description = "Liste des séances.",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = TrainingSessionResponse.class)))
    @APIResponse(responseCode = "404", description = "Plan introuvable pour cet utilisateur.")
    public Response list(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du plan hebdomadaire.", example = "1") @PathParam("planId") Long planId) {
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
    @Operation(summary = "Obtenir une séance d'un plan", description = "Recherche une séance appartenant au plan indiqué.")
    @APIResponse(
            responseCode = "200",
            description = "Séance trouvée.",
            content = @Content(schema = @Schema(implementation = TrainingSessionResponse.class)))
    @APIResponse(responseCode = "404", description = "Séance introuvable dans ce plan pour cet utilisateur.")
    public Response getById(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du plan hebdomadaire.", example = "1") @PathParam("planId") Long planId,
            @Parameter(description = "Identifiant de la séance.", example = "1") @PathParam("sessionId") Long sessionId) {
        return trainingSessionRepository.findByIdAndWeeklyPlanAndUser(sessionId, planId, userId)
                .map(session -> Response.ok(TrainingSessionResponse.from(session)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
