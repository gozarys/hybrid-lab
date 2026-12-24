package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.SportResponse;
import com.hybrid.persistence.repository.SportRepository;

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

@Path("/api/sports")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Sports", description = "Consultation du catalogue des sports et de leurs charges typiques.")
public class SportResource {

    private final SportRepository sportRepository;

    @Inject
    public SportResource(SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    @GET
    @Operation(summary = "Lister les sports", description = "Retourne les sports disponibles et leurs profils de charge.")
    @APIResponse(
            responseCode = "200",
            description = "Liste des sports.",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = SportResponse.class)))
    public List<SportResponse> list() {
        return sportRepository.listAll().stream()
                .map(SportResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Obtenir un sport", description = "Recherche un sport par son identifiant.")
    @APIResponse(
            responseCode = "200",
            description = "Sport trouvé.",
            content = @Content(schema = @Schema(implementation = SportResponse.class)))
    @APIResponse(responseCode = "404", description = "Sport introuvable.")
    public Response getById(
            @Parameter(description = "Identifiant du sport.", example = "1") @PathParam("id") Long id) {
        return sportRepository.findByIdOptional(id)
                .map(sport -> Response.ok(SportResponse.from(sport)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
