package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.FixedScheduleSlotRequest;
import com.hybrid.api.dto.FixedScheduleSlotResponse;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.FixedScheduleSlotRepository;
import com.hybrid.persistence.repository.SportRepository;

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

@Path("/api/users/{userId}/fixed-schedule-slots")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FixedScheduleSlotResource {

    private final AppUserRepository appUserRepository;
    private final FixedScheduleSlotRepository fixedScheduleSlotRepository;
    private final SportRepository sportRepository;

    @Inject
    public FixedScheduleSlotResource(
            AppUserRepository appUserRepository,
            FixedScheduleSlotRepository fixedScheduleSlotRepository,
            SportRepository sportRepository) {
        this.appUserRepository = appUserRepository;
        this.fixedScheduleSlotRepository = fixedScheduleSlotRepository;
        this.sportRepository = sportRepository;
    }

    @POST
    @Transactional
    public Response create(
            @PathParam("userId") Long userId,
            @Valid FixedScheduleSlotRequest request,
            @Context UriInfo uriInfo) {
        var user = appUserRepository.findByIdOptional(userId);
        var sport = sportRepository.findByIdOptional(request.sportId());
        if (user.isEmpty() || sport.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        FixedScheduleSlot slot = new FixedScheduleSlot(
                user.get(),
                sport.get(),
                request.dayOfWeek(),
                request.defaultDurationMin(),
                request.defaultRpe(),
                request.isActive());
        fixedScheduleSlotRepository.persist(slot);

        return Response.created(uriInfo.getAbsolutePathBuilder().path(slot.id.toString()).build())
                .entity(FixedScheduleSlotResponse.from(slot))
                .build();
    }

    @GET
    public Response list(@PathParam("userId") Long userId) {
        if (appUserRepository.findByIdOptional(userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<FixedScheduleSlotResponse> slots = fixedScheduleSlotRepository.listByUserId(userId).stream()
                .map(FixedScheduleSlotResponse::from)
                .toList();
        return Response.ok(slots).build();
    }

    @GET
    @Path("/{slotId}")
    public Response getById(
            @PathParam("userId") Long userId,
            @PathParam("slotId") Long slotId) {
        return fixedScheduleSlotRepository.findByIdAndUserId(slotId, userId)
                .map(slot -> Response.ok(FixedScheduleSlotResponse.from(slot)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{slotId}")
    @Transactional
    public Response update(
            @PathParam("userId") Long userId,
            @PathParam("slotId") Long slotId,
            @Valid FixedScheduleSlotRequest request) {
        return fixedScheduleSlotRepository.findByIdAndUserId(slotId, userId)
                .map(slot -> updateSlot(slot, request))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{slotId}")
    @Transactional
    public Response delete(
            @PathParam("userId") Long userId,
            @PathParam("slotId") Long slotId) {
        return fixedScheduleSlotRepository.findByIdAndUserId(slotId, userId)
                .map(slot -> {
                    fixedScheduleSlotRepository.delete(slot);
                    return Response.noContent().build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    private Response updateSlot(FixedScheduleSlot slot, FixedScheduleSlotRequest request) {
        return sportRepository.findByIdOptional(request.sportId())
                .map(sport -> {
                    slot.sport = sport;
                    slot.dayOfWeek = request.dayOfWeek();
                    slot.defaultDurationMin = request.defaultDurationMin();
                    slot.defaultRpe = request.defaultRpe();
                    slot.isActive = request.isActive();
                    return Response.ok(FixedScheduleSlotResponse.from(slot)).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
