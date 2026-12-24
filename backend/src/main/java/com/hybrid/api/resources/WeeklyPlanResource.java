package com.hybrid.api.resources;

import java.time.LocalDate;
import java.util.List;

import com.hybrid.api.dto.WeeklyPlanCreateRequest;
import com.hybrid.api.dto.WeeklyPlanResponse;
import com.hybrid.api.dto.WeeklyPlanUpdateRequest;
import com.hybrid.application.WeeklyPlanService;
import com.hybrid.persistence.entity.WeeklyPlan;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/api/users/{userId}/weekly-plans")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Plans hebdomadaires", description = "Gestion des plans d'entraînement hebdomadaires des utilisateurs.")
public class WeeklyPlanResource {

    private final AppUserRepository appUserRepository;
    private final WeeklyPlanRepository weeklyPlanRepository;
    private final WeeklyPlanService weeklyPlanService;

    @Inject
    public WeeklyPlanResource(
            AppUserRepository appUserRepository,
            WeeklyPlanRepository weeklyPlanRepository,
            WeeklyPlanService weeklyPlanService) {
        this.appUserRepository = appUserRepository;
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.weeklyPlanService = weeklyPlanService;
    }

    @GET
    @Operation(summary = "Lister les plans hebdomadaires", description = "Retourne les plans associés à l'utilisateur.")
    @APIResponse(
            responseCode = "200",
            description = "Liste des plans.",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = WeeklyPlanResponse.class)))
    @APIResponse(responseCode = "404", description = "Utilisateur introuvable.")
    public Response list(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId) {
        if (appUserRepository.findByIdOptional(userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<WeeklyPlanResponse> plans = weeklyPlanRepository.listByUserId(userId).stream()
                .map(WeeklyPlanResponse::from)
                .toList();
        return Response.ok(plans).build();
    }

    @POST
    @Operation(summary = "Créer un plan hebdomadaire", description = "Crée un plan pour la semaine de début indiquée.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = WeeklyPlanCreateRequest.class)))
    @APIResponse(
            responseCode = "201",
            description = "Plan créé.",
            content = @Content(schema = @Schema(implementation = WeeklyPlanResponse.class)))
    @APIResponse(responseCode = "400", description = "La date de début est invalide.")
    @APIResponse(responseCode = "404", description = "Utilisateur introuvable.")
    @APIResponse(responseCode = "409", description = "Un plan existe déjà pour cette semaine.")
    public Response create(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Valid WeeklyPlanCreateRequest request,
            @Context UriInfo uriInfo) {
        return appUserRepository.findByIdOptional(userId)
                .map(user -> {
                    WeeklyPlan plan = weeklyPlanService.create(user, request.weekStartDate());
                    return Response.created(uriInfo.getAbsolutePathBuilder().path(plan.id.toString()).build())
                            .entity(WeeklyPlanResponse.from(plan))
                            .build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/by-week/{weekStartDate}")
    @Operation(
            summary = "Obtenir ou créer un plan par semaine",
            description = "Retourne le plan existant de la semaine ou le crée s'il n'existe pas.")
    @APIResponse(
            responseCode = "200",
            description = "Plan existant retourné.",
            content = @Content(schema = @Schema(implementation = WeeklyPlanResponse.class)))
    @APIResponse(
            responseCode = "201",
            description = "Plan créé.",
            content = @Content(schema = @Schema(implementation = WeeklyPlanResponse.class)))
    @APIResponse(responseCode = "400", description = "La date de semaine n'est pas une date ISO valide.")
    @APIResponse(responseCode = "404", description = "Utilisateur introuvable.")
    public Response getOrCreateByWeek(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(
                    description = "Date du lundi de la semaine au format ISO (YYYY-MM-DD).",
                    example = "2026-12-21") @PathParam("weekStartDate") LocalDate weekStartDate,
            @Context UriInfo uriInfo) {
        return appUserRepository.findByIdOptional(userId)
                .map(user -> {
                    WeeklyPlanService.EnsureResult result = weeklyPlanService.ensure(user, weekStartDate);
                    if (!result.created()) {
                        return Response.ok(WeeklyPlanResponse.from(result.plan())).build();
                    }
                    return Response.created(uriInfo.getAbsolutePath())
                            .entity(WeeklyPlanResponse.from(result.plan()))
                            .build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/{planId}")
    @Operation(summary = "Obtenir un plan hebdomadaire", description = "Recherche un plan appartenant à l'utilisateur.")
    @APIResponse(
            responseCode = "200",
            description = "Plan trouvé.",
            content = @Content(schema = @Schema(implementation = WeeklyPlanResponse.class)))
    @APIResponse(responseCode = "404", description = "Plan introuvable pour cet utilisateur.")
    public Response getById(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du plan.", example = "1") @PathParam("planId") Long planId) {
        return weeklyPlanRepository.findByIdAndUserId(planId, userId)
                .map(plan -> Response.ok(WeeklyPlanResponse.from(plan)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{planId}")
    @Transactional
    @Operation(summary = "Modifier un plan hebdomadaire", description = "Met à jour le statut et les informations de fatigue.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = WeeklyPlanUpdateRequest.class)))
    @APIResponse(
            responseCode = "200",
            description = "Plan mis à jour.",
            content = @Content(schema = @Schema(implementation = WeeklyPlanResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données du plan sont invalides.")
    @APIResponse(responseCode = "404", description = "Plan introuvable pour cet utilisateur.")
    public Response update(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du plan.", example = "1") @PathParam("planId") Long planId,
            @Valid WeeklyPlanUpdateRequest request) {
        return weeklyPlanRepository.findByIdAndUserId(planId, userId)
                .map(plan -> updatePlan(plan, request))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    private static Response updatePlan(WeeklyPlan plan, WeeklyPlanUpdateRequest request) {
        plan.status = request.status();
        plan.fatigueLevel = request.fatigueLevel();
        plan.adaptationNote = request.adaptationNote();
        return Response.ok(WeeklyPlanResponse.from(plan)).build();
    }
}
