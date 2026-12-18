// Identifiant de la recette, passé dans l'URL (recipe.html?id=4)
const recipeId = pageParam("id");

// Au chargement : affichage de la recette et branchement des boutons
document.addEventListener("DOMContentLoaded", () => {
    loadRecipe();
    document.getElementById("servings").addEventListener("change", (event) => loadRecipe(event.target.value));
    document.getElementById("delete").addEventListener("click", deleteRecipe);
    document.getElementById("export").addEventListener("click", exportXml);
    document.getElementById("edit").href = `form.html?id=${recipeId}`;
});

// GET /api/recipes/{id}?servings=n : quantités recalculées par le serveur
async function loadRecipe(servings) {
    hideError();
    const query = servings ? `?servings=${encodeURIComponent(servings)}` : "";
    const result = await callApi(`${API}/recipes/${recipeId}${query}`);
    if (!result.ok) {
        showError(errorText(result));
        return;
    }
    renderRecipe(result.data);
}

// Remplit la page avec les données de la recette
function renderRecipe(recipe) {
    document.title = `MealPlanner - ${recipe.title}`;
    document.getElementById("title").textContent = recipe.title;
    document.getElementById("description").textContent = recipe.description || "";
    document.getElementById("meta").textContent =
        `${recipe.duration} min · rating ${recipe.rating ?? "-"}/5` + (recipe.favorite ? " · favorite" : "");
    document.getElementById("tags").innerHTML =
        recipe.tags.map(t => `<span class="tag">${escapeHtml(t)}</span>`).join("");
    document.getElementById("servings").value = recipe.servings;
    document.getElementById("ingredients").innerHTML = recipe.ingredients.map(i =>
        `<tr><td>${escapeHtml(i.name)}</td><td>${escapeHtml(formatQuantity(i))}</td><td>${escapeHtml(i.category)}</td></tr>`
    ).join("");
    document.getElementById("steps").innerHTML =
        recipe.steps.map(s => `<li>${escapeHtml(s)}</li>`).join("");
    document.getElementById("recipe").classList.remove("hidden");
}

// DELETE /api/recipes/{id} : retour à l'accueil, ou message d'erreur (ex. 409 si dans le menu)
async function deleteRecipe() {
    if (!window.confirm("Delete this recipe?")) {
        return;
    }
    const result = await callApi(`${API}/recipes/${recipeId}`, { method: "DELETE" });
    if (result.status === 204) {
        window.location.href = "index.html";
    } else {
        showError(errorText(result));
    }
}

// Bonus : récupère la représentation XML et propose de la télécharger
async function exportXml() {
    const response = await fetch(`${API}/recipes/${recipeId}`, { headers: { "Accept": "application/xml" } });
    if (!response.ok) {
        showError("Error " + response.status);
        return;
    }
    const blob = await response.blob();
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = `recipe-${recipeId}.xml`;
    link.click();
    URL.revokeObjectURL(link.href);
}
