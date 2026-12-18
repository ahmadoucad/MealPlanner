# MealPlanner

Cheikh Ahmadou DIOP, Master 2 SD, parcours SIME, Université de Rouen Normandie.

## Architecture

Service web REST en Jakarta REST avec CDI, JSON-B et JAXB, et un client web en HTML, CSS et JavaScript.

- model : Recipe, Ingredient, RecipePatch, TagCount, MealSlot et WeeklyMenu
- repository : RecipeRepository (recettes chargées depuis recipes.json) et MenuRepository (menu de la semaine)
- resource : ApplicationConfig (API sous /api), RecipeResource, TagResource, MenuResource et la gestion des erreurs en JSON
- client web : index.html, recipe.html, form.html et menu.html, qui appellent l'API avec fetch
- bonus : RecipeClient et RecipeImporter (client Jakarta REST en ligne de commande) et le bouton Export XML

Le WAR se trouve dans target/mealplanner.war
