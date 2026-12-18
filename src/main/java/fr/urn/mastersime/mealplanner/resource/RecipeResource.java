package fr.urn.mastersime.mealplanner.resource;

import fr.urn.mastersime.mealplanner.model.InvalidDataException;
import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipePatch;
import fr.urn.mastersime.mealplanner.repository.MenuRepository;
import fr.urn.mastersime.mealplanner.repository.RecipeRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

// Ressource /api/recipes : le catalogue de recettes
@Path("recipes")
@RequestScoped
public class RecipeResource {

    @Inject
    private RecipeRepository repository;

    // Étape 2 : le menu fait référence aux recettes
    @Inject
    private MenuRepository menuRepository;

    @Context
    private UriInfo uriInfo;

    // GET /api/recipes?q=...&tag=...&maxTime=... : liste filtrée
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(@QueryParam("q") String keyword,
                               @QueryParam("tag") String tag,
                               @QueryParam("maxTime") String maxTime) {
        try {
            Integer max = Params.positiveInt("maxTime", maxTime);
            return Response.ok(repository.findAll(keyword, tag, max)).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // GET /api/recipes/{id}?servings=n : détail en JSON ou XML (selon Accept)
    @GET
    @Path("{id: [0-9]+}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response getRecipe(@PathParam("id") int id, @QueryParam("servings") String servings) {
        try {
            Integer count = Params.positiveInt("servings", servings);
            Recipe recipe = (count == null) ? repository.findById(id) : repository.findById(id, count);
            if (recipe == null) {
                return notFound(id);
            }
            return Response.ok(recipe).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // POST /api/recipes (JSON) : création, 201 + en-tête Location
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipe(Recipe recipe) {
        if (recipe == null) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, "Request body is required");
        }
        try {
            Recipe created = repository.add(recipe);
            URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
            return Response.created(uri).entity(created).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // POST /api/recipes (formulaire HTML) : création rapide puis redirection 303 vers la page de la recette
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response quickCreateRecipe(@FormParam("title") String title,
                                      @FormParam("duration") String duration,
                                      @FormParam("servings") String servings,
                                      @FormParam("tags") String tags) {
        try {
            Recipe recipe = new Recipe();
            recipe.setTitle(title);
            recipe.setDescription("");
            recipe.setDuration(Params.positiveInt("duration", duration));
            recipe.setServings(Params.positiveInt("servings", servings));
            recipe.setTags(splitTags(tags));
            Recipe created = repository.add(recipe);
            URI page = uriInfo.getBaseUri().resolve("../recipe.html?id=" + created.getId());
            return Response.seeOther(page).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // PUT /api/recipes/{id} : remplacement complet
    @PUT
    @Path("{id: [0-9]+}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response replaceRecipe(@PathParam("id") int id, Recipe recipe) {
        if (recipe == null) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, "Request body is required");
        }
        try {
            Recipe replaced = repository.replace(id, recipe);
            return (replaced == null) ? notFound(id) : Response.ok(replaced).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // PATCH /api/recipes/{id} : modification de la note et/ou du favori
    @PATCH
    @Path("{id: [0-9]+}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchRecipe(@PathParam("id") int id, RecipePatch patch) {
        if (patch == null) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, "Request body is required");
        }
        try {
            Recipe patched = repository.patch(id, patch);
            return (patched == null) ? notFound(id) : Response.ok(patched).build();
        } catch (InvalidDataException e) {
            return ErrorMessage.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    // DELETE /api/recipes/{id} : suppression, 204 sans contenu, 409 si la recette est dans le menu
    @DELETE
    @Path("{id: [0-9]+}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRecipe(@PathParam("id") int id) {
        MealSlot slot = menuRepository.findSlotUsing(id);
        if (slot != null) {
            return ErrorMessage.response(Response.Status.CONFLICT, "Recipe " + id
                    + " is used in this week's menu (" + slot.getDay() + ", " + slot.getMeal() + ")");
        }
        if (!repository.delete(id)) {
            return notFound(id);
        }
        return Response.noContent().build();
    }

    // Réponse 404 commune
    private Response notFound(int id) {
        return ErrorMessage.response(Response.Status.NOT_FOUND, "Recipe " + id + " not found");
    }

    // "vegetarian, quick" -> ["vegetarian", "quick"]
    private List<String> splitTags(String tags) {
        List<String> result = new ArrayList<>();
        if (tags != null) {
            for (String tag : tags.split(",")) {
                if (!tag.isBlank()) {
                    result.add(tag.trim().toLowerCase());
                }
            }
        }
        return result;
    }
}
