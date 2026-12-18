package fr.urn.mastersime.mealplanner.resource;

import fr.urn.mastersime.mealplanner.model.InvalidDataException;
import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.repository.MenuRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

// Ressource /api/menu : le menu de la semaine courante
@Path("menu")
@RequestScoped
public class MenuResource {

    // Seuls les jours et repas connus sont acceptés (sinon 404 automatique)
    private static final String SLOT_PATH =
            "{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}";

    @Inject
    private MenuRepository repository;

    @Context
    private UriInfo uriInfo;

    // GET /api/menu : semaine et créneaux remplis
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMenu() {
        return Response.ok(repository.getMenu()).build();
    }

    // PUT /api/menu/{day}/{meal} : 201 si le créneau était vide, 200 s'il est remplacé
    @PUT
    @Path(SLOT_PATH)
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putSlot(@PathParam("day") String day, @PathParam("meal") String meal, MealSlot slot) {
        if (slot == null) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, "Request body is required");
        }
        try {
            boolean created = repository.put(day, meal, slot);
            if (created) {
                return Response.created(uriInfo.getAbsolutePath()).entity(slot).build();
            }
            return Response.ok(slot).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // DELETE /api/menu/{day}/{meal} : vide un créneau
    @DELETE
    @Path(SLOT_PATH)
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSlot(@PathParam("day") String day, @PathParam("meal") String meal) {
        if (!repository.delete(day, meal)) {
            return ErrorMessage.response(Response.Status.NOT_FOUND, "No recipe on " + day + " " + meal);
        }
        return Response.noContent().build();
    }

    // DELETE /api/menu : vide toute la semaine
    @DELETE
    public Response clearMenu() {
        repository.clear();
        return Response.noContent().build();
    }
}
