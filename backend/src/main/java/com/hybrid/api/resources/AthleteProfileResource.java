package com.hybrid.api.resources;

import com.hybrid.api.dto.AthleteProfileRequest;
import com.hybrid.api.dto.AthleteProfileResponse;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.entity.AthleteProfile;
import com.hybrid.persistence.repository.AppUserRepository;
import com.hybrid.persistence.repository.AthleteProfileRepository;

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
    public Response get(@PathParam("userId") Long userId) {
        return athleteProfileRepository.findByIdOptional(userId)
                .map(profile -> Response.ok(AthleteProfileResponse.from(profile)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Transactional
    public Response create(
            @PathParam("userId") Long userId,
            @Valid AthleteProfileRequest request,
            @Context UriInfo uriInfo) {
        return appUserRepository.findByIdOptional(userId)
                .map(user -> createForUser(user, request, uriInfo))
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Transactional
    public Response update(
            @PathParam("userId") Long userId,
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
