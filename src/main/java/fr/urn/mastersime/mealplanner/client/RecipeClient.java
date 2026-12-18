package fr.urn.mastersime.mealplanner.client;

import fr.urn.mastersime.mealplanner.model.Ingredient;
import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.resource.ErrorMessage;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Bonus : affiche les ingrédients d'une recette pour un nombre de personnes donné
// Usage : RecipeClient <id> <servings> [urlDeBase]
public class RecipeClient {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/mealplanner/api";

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: RecipeClient <id> <servings> [baseUrl]");
            return;
        }
        String baseUrl = args.length > 2 ? args[2] : DEFAULT_BASE_URL;

        // Client Jakarta REST : GET /api/recipes/{id}?servings=n en JSON
        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(baseUrl)
                    .path("recipes")
                    .path(args[0])
                    .queryParam("servings", args[1])
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            // 200 : affichage des ingrédients, sinon message d'erreur renvoyé par le service
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                Recipe recipe = response.readEntity(Recipe.class);
                System.out.println(recipe.getTitle() + " (" + recipe.getServings() + " servings)");
                for (Ingredient ingredient : recipe.getIngredients()) {
                    String unit = ingredient.getUnit() == null || ingredient.getUnit().isEmpty()
                            ? "" : " " + ingredient.getUnit();
                    System.out.println("- " + ingredient.getName() + " : " + ingredient.getQuantity() + unit);
                }
            } else {
                ErrorMessage error = response.readEntity(ErrorMessage.class);
                System.out.println("Error " + error.getStatus() + " : " + error.getMessage());
            }
        } finally {
            client.close();
        }
    }
}
