package fr.urn.mastersime.mealplanner.resource;

import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.repository.RecipeRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

// Ressource /api/tags : les tags et les recettes associées
@Path("tags")
@RequestScoped
public class TagResource {

    @Inject
    private RecipeRepository repository;

    // GET /api/tags : tags avec leur nombre de recettes
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTags() {
        return Response.ok(repository.findTags()).build();
    }

    // GET /api/tags/{tag}/recipes : recettes d'un tag (404 si aucun)
    @GET
    @Path("{tag}/recipes")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipesByTag(@PathParam("tag") String tag) {
        List<Recipe> recipes = repository.findAll(null, tag, null);
        if (recipes.isEmpty()) {
            return ErrorMessage.response(Response.Status.NOT_FOUND, "Tag '" + tag + "' not found");
        }
        return Response.ok(recipes).build();
    }
}
