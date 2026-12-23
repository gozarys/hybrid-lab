package com.hybrid.api.resources;

import java.time.LocalDate;

import com.hybrid.api.dto.SessionStatusRequest;
import com.hybrid.api.dto.SessionStatusResponse;
import com.hybrid.api.dto.TrainingSessionRequest;
import com.hybrid.api.dto.TrainingSessionResponse;
import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;
import com.hybrid.persistence.entity.TrainingSession;
import com.hybrid.persistence.repository.SportRepository;
import com.hybrid.persistence.repository.TrainingSessionRepository;
import com.hybrid.persistence.repository.WeeklyPlanRepository;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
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

@Path("/api/training-sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TrainingSessionResource {

    private final TrainingSessionRepository trainingSessionRepository;
    private final WeeklyPlanRepository weeklyPlanRepository;
    private final SportRepository sportRepository;

    @Inject
    public TrainingSessionResource(
            TrainingSessionRepository trainingSessionRepository,
            WeeklyPlanRepository weeklyPlanRepository,
            SportRepository sportRepository) {
        this.trainingSessionRepository = trainingSessionRepository;
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.sportRepository = sportRepository;
    }

    @POST
    @Transactional
    public Response create(
            @Valid TrainingSessionRequest request,
            @Context UriInfo uriInfo) {
        var weeklyPlan = weeklyPlanRepository.findByIdOptional(request.weeklyPlanId());
        var sport = sportRepository.findByIdOptional(request.sportId());
        if (weeklyPlan.isEmpty() || sport.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (!isScheduledWithinPlanWeek(request.scheduledDate(), weeklyPlan.get().weekStartDate)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        TrainingSession session = new TrainingSession(
                weeklyPlan.get(),
                sport.get(),
                request.scheduledDate(),
                request.sessionType(),
                SessionSource.MANUAL,
                SessionStatus.PLANNED,
                request.plannedDurationMin(),
                request.plannedRpe(),
                request.actualDurationMin(),
                request.actualRpe());
        trainingSessionRepository.persist(session);

        return Response.created(uriInfo.getAbsolutePathBuilder().path(session.id.toString()).build())
                .entity(TrainingSessionResponse.from(session))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(
            @PathParam("id") Long id,
            @Valid TrainingSessionRequest request) {
        return trainingSessionRepository.findByIdOptional(id)
                .map(session -> updateSession(session, request))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        return trainingSessionRepository.findByIdOptional(id)
                .map(session -> {
                    trainingSessionRepository.delete(session);
                    return Response.noContent().build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/{id}/status")
    public Response getStatus(@PathParam("id") Long id) {
        return trainingSessionRepository.findByIdOptional(id)
                .map(session -> Response.ok(new SessionStatusResponse(session.status)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{id}/status")
    @Transactional
    public Response updateStatus(
            @PathParam("id") Long id,
            @Valid SessionStatusRequest request) {
        return trainingSessionRepository.findByIdOptional(id)
                .map(session -> {
                    session.status = request.status();
                    return Response.ok(new SessionStatusResponse(session.status)).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    private Response updateSession(TrainingSession session, TrainingSessionRequest request) {
        var weeklyPlan = weeklyPlanRepository.findByIdOptional(request.weeklyPlanId());
        var sport = sportRepository.findByIdOptional(request.sportId());
        if (weeklyPlan.isEmpty() || sport.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (!isScheduledWithinPlanWeek(request.scheduledDate(), weeklyPlan.get().weekStartDate)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        session.weeklyPlan = weeklyPlan.get();
        session.sport = sport.get();
        session.scheduledDate = request.scheduledDate();
        session.sessionType = request.sessionType();
        session.plannedDurationMin = request.plannedDurationMin();
        session.plannedRpe = request.plannedRpe();
        session.actualDurationMin = request.actualDurationMin();
        session.actualRpe = request.actualRpe();

        return Response.ok(TrainingSessionResponse.from(session)).build();
    }

    private static boolean isScheduledWithinPlanWeek(
            LocalDate scheduledDate,
            LocalDate weekStartDate) {
        return !scheduledDate.isBefore(weekStartDate)
                && scheduledDate.isBefore(weekStartDate.plusDays(7));
    }
}
