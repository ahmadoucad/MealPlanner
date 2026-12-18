package fr.urn.mastersime.mealplanner.client;

import fr.urn.mastersime.mealplanner.model.Recipe;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

// Bonus : lit des recettes dans un fichier JSON et les ajoute au service par des requêtes POST
// Usage : RecipeImporter <fichier.json> [urlDeBase]
public class RecipeImporter {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/mealplanner/api";

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: RecipeImporter <file.json> [baseUrl]");
            return;
        }
        String baseUrl = args.length > 1 ? args[1] : DEFAULT_BASE_URL;

        // Lecture du fichier JSON avec JSON-B
        Type listType = new ArrayList<Recipe>() { }.getClass().getGenericSuperclass();
        List<Recipe> recipes;
        try (Reader reader = new FileReader(args[0]); Jsonb jsonb = JsonbBuilder.create()) {
            recipes = jsonb.fromJson(reader, listType);
        }

        // Une requête POST par recette : affichage du code de statut et de l'URL créée
        Client client = ClientBuilder.newClient();
        try {
            WebTarget target = client.target(baseUrl).path("recipes");
            for (Recipe recipe : recipes) {
                Response response = target.request(MediaType.APPLICATION_JSON)
                        .post(Entity.json(recipe));
                String location = response.getLocation() == null ? "-" : response.getLocation().toString();
                System.out.println(recipe.getTitle() + " -> " + response.getStatus() + " " + location);
                response.close();
            }
        } finally {
            client.close();
        }
    }
}
