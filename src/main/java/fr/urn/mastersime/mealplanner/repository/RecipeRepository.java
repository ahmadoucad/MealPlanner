package fr.urn.mastersime.mealplanner.repository;

import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipePatch;
import fr.urn.mastersime.mealplanner.model.TagCount;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Gestion du catalogue de recettes, en mémoire
@ApplicationScoped
public class RecipeRepository {

    private final Map<Integer, Recipe> recipes = new TreeMap<>();
    private int nextId = 1;

    // Au démarrage : lecture de recipes.json (classpath) avec JSON-B
    @PostConstruct
    public void init() {
        Type listType = new ArrayList<Recipe>() { }.getClass().getGenericSuperclass();
        try (InputStream in = getClass().getResourceAsStream("/recipes.json");
             Jsonb jsonb = JsonbBuilder.create()) {
            List<Recipe> loaded = jsonb.fromJson(in, listType);
            for (Recipe recipe : loaded) {
                recipes.put(recipe.getId(), recipe);
                nextId = Math.max(nextId, recipe.getId() + 1);
            }
        } catch (Exception e) {
            System.err.println("Unable to load recipes.json: " + e.getMessage());
        }
    }

    // Recettes filtrées par mot-clé, tag et durée maximale (paramètres null = pas de filtre)
    public synchronized List<Recipe> findAll(String keyword, String tag, Integer maxTime) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : recipes.values()) {
            if (recipe.matchesKeyword(keyword) && recipe.hasTag(tag) && recipe.lastsAtMost(maxTime)) {
                result.add(recipe);
            }
        }
        return result;
    }

    // Recherche par identifiant (null si absente)
    public synchronized Recipe findById(int id) {
        return recipes.get(id);
    }

    // Recette avec les quantités recalculées (null si absente)
    public synchronized Recipe findById(int id, int servings) {
        Recipe recipe = recipes.get(id);
        return recipe == null ? null : recipe.scaledTo(servings);
    }

    // Création : vérification puis attribution de l'identifiant
    public synchronized Recipe add(Recipe recipe) {
        recipe.validate();
        recipe.setId(nextId++);
        recipes.put(recipe.getId(), recipe);
        return recipe;
    }

    // Remplacement complet (null si la recette n'existe pas)
    public synchronized Recipe replace(int id, Recipe recipe) {
        if (!recipes.containsKey(id)) {
            return null;
        }
        recipe.validate();
        recipe.setId(id);
        recipes.put(id, recipe);
        return recipe;
    }

    // Modification partielle de la note et/ou du favori (null si la recette n'existe pas)
    public synchronized Recipe patch(int id, RecipePatch patch) {
        Recipe recipe = recipes.get(id);
        if (recipe == null) {
            return null;
        }
        patch.validate();
        patch.applyTo(recipe);
        return recipe;
    }

    // Suppression (false si la recette n'existe pas)
    public synchronized boolean delete(int id) {
        return recipes.remove(id) != null;
    }

    // Liste des tags avec le nombre de recettes associées, triée par nom
    public synchronized List<TagCount> findTags() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Recipe recipe : recipes.values()) {
            for (String tag : recipe.getTags()) {
                counts.merge(tag, 1, Integer::sum);
            }
        }
        List<TagCount> result = new ArrayList<>();
        counts.forEach((tag, count) -> result.add(new TagCount(tag, count)));
        return result;
    }
}
