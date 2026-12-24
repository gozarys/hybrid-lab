package com.hybrid.api.resources;

import com.hybrid.api.dto.AthleteProfileRequest;
import com.hybrid.api.dto.AthleteProfileResponse;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.AthleteProfile;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.AthleteProfileRepository;

import org.eclipse.microprofile.openapi.annotations.Operation;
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

@Path("/api/users/{userId}/athlete-profile")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Profil athlète", description = "Gestion du profil sportif associé à un utilisateur.")
public class AthleteProfileResource {

    private final AppUserRepository appUserRepository;
    private final AthleteProfileRepository athleteProfileRepository;

    @Inject
    public AthleteProfileResource(
            AppUserRepository appUserRepository,
            AthleteProfileRepository athleteProfileRepository) {
        this.appUserRepository = appUserRepository;
        this.athleteProfileRepository = athleteProfileRepository;
    }

    @GET
    @Operation(summary = "Obtenir le profil athlète", description = "Retourne le profil de l'utilisateur demandé.")
    @APIResponse(
            responseCode = "200",
            description = "Profil trouvé.",
            content = @Content(schema = @Schema(implementation = AthleteProfileResponse.class)))
    @APIResponse(responseCode = "404", description = "Profil introuvable pour cet utilisateur.")
    public Response get(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId) {
        return athleteProfileRepository.findByIdOptional(userId)
                .map(profile -> Response.ok(AthleteProfileResponse.from(profile)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Transactional
    @Operation(summary = "Créer un profil athlète", description = "Crée le profil sportif de l'utilisateur.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = AthleteProfileRequest.class)))
    @APIResponse(
            responseCode = "201",
            description = "Profil créé.",
            content = @Content(schema = @Schema(implementation = AthleteProfileResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données du profil sont invalides.")
    @APIResponse(responseCode = "404", description = "Utilisateur introuvable.")
    @APIResponse(responseCode = "409", description = "Un profil existe déjà pour cet utilisateur.")
    public Response create(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Valid AthleteProfileRequest request,
            @Context UriInfo uriInfo) {
        return appUserRepository.findByIdOptional(userId)
                .map(user -> createForUser(user, request, uriInfo))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Transactional
    @Operation(summary = "Modifier le profil athlète", description = "Remplace les informations du profil existant.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = AthleteProfileRequest.class)))
    @APIResponse(
            responseCode = "200",
            description = "Profil mis à jour.",
            content = @Content(schema = @Schema(implementation = AthleteProfileResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données du profil sont invalides.")
    @APIResponse(responseCode = "404", description = "Profil introuvable pour cet utilisateur.")
    public Response update(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("userId") Long userId,
            @Valid AthleteProfileRequest request) {
        return athleteProfileRepository.findByIdOptional(userId)
                .map(profile -> {
                    profile.experienceLevel = request.experienceLevel();
                    profile.primaryGoal = request.primaryGoal();
                    profile.availableDaysMask = request.availableDaysMask();
                    return Response.ok(AthleteProfileResponse.from(profile)).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    private Response createForUser(AppUser user, AthleteProfileRequest request, UriInfo uriInfo) {
        if (athleteProfileRepository.findByIdOptional(user.id).isPresent()) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        AthleteProfile profile = new AthleteProfile(
                user,
                request.experienceLevel(),
                request.primaryGoal(),
                request.availableDaysMask());
        athleteProfileRepository.persist(profile);

        return Response.created(uriInfo.getAbsolutePath())
                .entity(AthleteProfileResponse.from(profile))
                .build();
    }
}
