package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.FixedScheduleSlotRequest;
import com.hybrid.api.dto.FixedScheduleSlotResponse;
import com.hybrid.persistence.entity.FixedScheduleSlot;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.FixedScheduleSlotRepository;
import com.hybrid.persistence.repository.SportRepository;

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
@Tag(name = "Créneaux fixes", description = "Gestion des créneaux d'entraînement récurrents d'un utilisateur.")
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
    @Operation(summary = "Créer un créneau fixe", description = "Ajoute un créneau récurrent associé à un sport.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = FixedScheduleSlotRequest.class)))
    @APIResponse(
            responseCode = "201",
            description = "Créneau créé.",
            content = @Content(schema = @Schema(implementation = FixedScheduleSlotResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données du créneau sont invalides.")
    @APIResponse(responseCode = "404", description = "Utilisateur ou sport introuvable.")
    public Response create(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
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
    @Operation(summary = "Lister les créneaux fixes", description = "Retourne les créneaux fixes de l'utilisateur.")
    @APIResponse(
            responseCode = "200",
            description = "Liste des créneaux fixes.",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = FixedScheduleSlotResponse.class)))
    @APIResponse(responseCode = "404", description = "Utilisateur introuvable.")
    public Response list(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId) {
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
    @Operation(summary = "Obtenir un créneau fixe", description = "Recherche un créneau appartenant à l'utilisateur.")
    @APIResponse(
            responseCode = "200",
            description = "Créneau trouvé.",
            content = @Content(schema = @Schema(implementation = FixedScheduleSlotResponse.class)))
    @APIResponse(responseCode = "404", description = "Créneau introuvable pour cet utilisateur.")
    public Response getById(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du créneau fixe.", example = "1") @PathParam("slotId") Long slotId) {
        return fixedScheduleSlotRepository.findByIdAndUserId(slotId, userId)
                .map(slot -> Response.ok(FixedScheduleSlotResponse.from(slot)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{slotId}")
    @Transactional
    @Operation(summary = "Modifier un créneau fixe", description = "Met à jour les paramètres d'un créneau existant.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = FixedScheduleSlotRequest.class)))
    @APIResponse(
            responseCode = "200",
            description = "Créneau mis à jour.",
            content = @Content(schema = @Schema(implementation = FixedScheduleSlotResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données du créneau sont invalides.")
    @APIResponse(responseCode = "404", description = "Créneau ou sport introuvable.")
    public Response update(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du créneau fixe.", example = "1") @PathParam("slotId") Long slotId,
            @Valid FixedScheduleSlotRequest request) {
        return fixedScheduleSlotRepository.findByIdAndUserId(slotId, userId)
                .map(slot -> updateSlot(slot, request))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{slotId}")
    @Transactional
    @Operation(summary = "Supprimer un créneau fixe", description = "Supprime un créneau appartenant à l'utilisateur.")
    @APIResponse(responseCode = "204", description = "Créneau supprimé.")
    @APIResponse(responseCode = "404", description = "Créneau introuvable pour cet utilisateur.")
    public Response delete(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Parameter(description = "Identifiant du créneau fixe.", example = "1") @PathParam("slotId") Long slotId) {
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
