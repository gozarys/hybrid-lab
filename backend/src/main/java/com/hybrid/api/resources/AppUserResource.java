package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.AppUserRequest;
import com.hybrid.api.dto.AppUserResponse;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.repository.AppUserRepository;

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

@Path("/api/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AppUserResource {

    private final AppUserRepository appUserRepository;

    @Inject
    public AppUserResource(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GET
    public List<AppUserResponse> list() {
        return appUserRepository.listAll().stream()
                .map(AppUserResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> Response.ok(AppUserResponse.from(user)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Transactional
    public Response create(@Valid AppUserRequest request, @Context UriInfo uriInfo) {
        AppUser user = new AppUser(request.email(), request.displayName());
        appUserRepository.persist(user);

        return Response.created(uriInfo.getAbsolutePathBuilder().path(user.id.toString()).build())
                .entity(AppUserResponse.from(user))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid AppUserRequest request) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> {
                    user.email = request.email();
                    user.displayName = request.displayName();
                    return Response.ok(AppUserResponse.from(user)).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> {
                    appUserRepository.delete(user);
                    return Response.noContent().build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
