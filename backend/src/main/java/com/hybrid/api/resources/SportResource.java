package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.SportResponse;
import com.hybrid.persistence.repository.SportRepository;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/sports")
@Produces(MediaType.APPLICATION_JSON)
public class SportResource {

    private final SportRepository sportRepository;

    @Inject
    public SportResource(SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    @GET
    public List<SportResponse> list() {
        return sportRepository.listAll().stream()
                .map(SportResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return sportRepository.findByIdOptional(id)
                .map(sport -> Response.ok(SportResponse.from(sport)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
