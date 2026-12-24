package com.hybrid.api.resources;

import java.util.List;

import com.hybrid.api.dto.AppUserRequest;
import com.hybrid.api.dto.AppUserResponse;
import com.hybrid.application.AppUserService;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.repository.AppUserRepository;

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

@Path("/api/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs de l'application.")
public class AppUserResource {

    private final AppUserRepository appUserRepository;
    private final AppUserService appUserService;

    @Inject
    public AppUserResource(AppUserRepository appUserRepository, AppUserService appUserService) {
        this.appUserRepository = appUserRepository;
        this.appUserService = appUserService;
    }

    @GET
    @Operation(summary = "Lister les utilisateurs", description = "Retourne tous les utilisateurs enregistrés.")
    @APIResponse(
            responseCode = "200",
            description = "Liste des utilisateurs.",
            content = @Content(schema = @Schema(
                    type = SchemaType.ARRAY,
                    implementation = AppUserResponse.class)))
    public List<AppUserResponse> list() {
        return appUserRepository.listAll().stream()
                .map(AppUserResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Obtenir un utilisateur", description = "Recherche un utilisateur par son identifiant.")
    @APIResponse(
            responseCode = "200",
            description = "Utilisateur trouvé.",
            content = @Content(schema = @Schema(implementation = AppUserResponse.class)))
    @APIResponse(responseCode = "404", description = "Aucun utilisateur ne correspond à cet identifiant.")
    public Response getById(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("id") Long id) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> Response.ok(AppUserResponse.from(user)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Operation(summary = "Créer un utilisateur", description = "Crée un utilisateur et retourne son URI dans l'en-tête Location.")
    @RequestBody(
            required = true,
            content = @Content(schema = @Schema(implementation = AppUserRequest.class)))
    @APIResponse(
            responseCode = "201",
            description = "Utilisateur créé.",
            content = @Content(schema = @Schema(implementation = AppUserResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données fournies sont invalides.")
    @APIResponse(responseCode = "409", description = "Un utilisateur possède déjà cette adresse e-mail.")
    public Response create(@Valid AppUserRequest request, @Context UriInfo uriInfo) {
        AppUser user = appUserService.create(request.email(), request.displayName());

        return Response.created(uriInfo.getAbsolutePathBuilder().path(user.id.toString()).build())
                .entity(AppUserResponse.from(user))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Modifier un utilisateur", description = "Met à jour l'adresse e-mail et le nom affiché.")
    @RequestBody(
            required = true,
            content = @Content(schema = @Schema(implementation = AppUserRequest.class)))
    @APIResponse(
            responseCode = "200",
            description = "Utilisateur mis à jour.",
            content = @Content(schema = @Schema(implementation = AppUserResponse.class)))
    @APIResponse(responseCode = "400", description = "Les données fournies sont invalides.")
    @APIResponse(responseCode = "404", description = "Aucun utilisateur ne correspond à cet identifiant.")
    @APIResponse(responseCode = "409", description = "Un autre utilisateur possède déjà cette adresse e-mail.")
    public Response update(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("id") Long id,
            @Valid AppUserRequest request) {
        return appUserService.update(id, request.email(), request.displayName())
                .map(user -> {
                    return Response.ok(AppUserResponse.from(user)).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime l'utilisateur correspondant à l'identifiant.")
    @APIResponse(responseCode = "204", description = "Utilisateur supprimé.")
    @APIResponse(responseCode = "404", description = "Aucun utilisateur ne correspond à cet identifiant.")
    public Response delete(
            @Parameter(description = "Identifiant de l'utilisateur.", example = "1") @PathParam("id") Long id) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> {
                    appUserRepository.delete(user);
                    return Response.noContent().build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
