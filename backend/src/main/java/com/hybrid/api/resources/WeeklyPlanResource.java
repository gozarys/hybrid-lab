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
    public Response list(@PathParam("userId") Long userId) {
        if (appUserRepository.findByIdOptional(userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<WeeklyPlanResponse> plans = weeklyPlanRepository.listByUserId(userId).stream()
                .map(WeeklyPlanResponse::from)
                .toList();
        return Response.ok(plans).build();
    }

    @POST
    public Response create(
            @PathParam("userId") Long userId,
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
    public Response getOrCreateByWeek(
            @PathParam("userId") Long userId,
            @PathParam("weekStartDate") LocalDate weekStartDate,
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
    public Response getById(
            @PathParam("userId") Long userId,
            @PathParam("planId") Long planId) {
        return weeklyPlanRepository.findByIdAndUserId(planId, userId)
                .map(plan -> Response.ok(WeeklyPlanResponse.from(plan)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{planId}")
    @Transactional
    public Response update(
            @PathParam("userId") Long userId,
            @PathParam("planId") Long planId,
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
