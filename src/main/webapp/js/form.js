// Identifiant de la recette à modifier (absent = création)
const editedId = pageParam("id");

// Unités et catégories proposées pour les ingrédients
const UNITS = ["", "g", "kg", "mL", "L", "tsp", "tbsp"];
const CATEGORIES = ["vegetables", "grocery", "dairy", "meat", "fish"];

// Au chargement : formulaire vide (création) ou pré-rempli (modification)
document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("addIngredient").addEventListener("click", () => addIngredientRow());
    document.getElementById("recipeForm").addEventListener("submit", saveRecipe);
    if (editedId) {
        document.getElementById("formTitle").textContent = "Edit recipe";
        document.getElementById("quick").classList.add("hidden");
        await loadRecipe();
    } else {
        addIngredientRow();
    }
});

// GET /api/recipes/{id} pour pré-remplir le formulaire
async function loadRecipe() {
    const result = await callApi(`${API}/recipes/${editedId}`);
    if (!result.ok) {
        showError(errorText(result));
        return;
    }
    const recipe = result.data;
    document.getElementById("title").value = recipe.title;
    document.getElementById("description").value = recipe.description || "";
    document.getElementById("duration").value = recipe.duration;
    document.getElementById("servingsInput").value = recipe.servings;
    document.getElementById("tagsInput").value = recipe.tags.join(", ");
    document.getElementById("rating").value = recipe.rating ?? "";
    document.getElementById("favorite").checked = recipe.favorite;
    document.getElementById("stepsInput").value = recipe.steps.join("\n");
    recipe.ingredients.forEach(addIngredientRow);
}

// Ajoute une ligne de saisie d'ingrédient
function addIngredientRow(ingredient = { name: "", quantity: "", unit: "", category: "grocery" }) {
    const row = document.createElement("div");
    row.className = "ingredient-row";
    row.innerHTML = `
        <input type="text" class="ing-name" placeholder="Name" value="${escapeHtml(ingredient.name)}">
        <input type="number" class="ing-quantity" placeholder="Qty" step="any" value="${escapeHtml(ingredient.quantity)}">
        <select class="ing-unit">${UNITS.map(u =>
            `<option value="${u}" ${u === ingredient.unit ? "selected" : ""}>${u || "pcs"}</option>`).join("")}</select>
        <select class="ing-category">${CATEGORIES.map(c =>
            `<option ${c === ingredient.category ? "selected" : ""}>${c}</option>`).join("")}</select>
        <button type="button" class="btn danger">&times;</button>`;
    row.querySelector("button").addEventListener("click", () => row.remove());
    document.getElementById("ingredientRows").appendChild(row);
}

// Construit l'objet recette à partir du formulaire
function readForm() {
    const numberOrNull = (id) => {
        const value = document.getElementById(id).value;
        return value === "" ? null : Number(value);
    };
    return {
        title: document.getElementById("title").value.trim(),
        description: document.getElementById("description").value.trim(),
        duration: numberOrNull("duration"),
        servings: numberOrNull("servingsInput"),
        tags: document.getElementById("tagsInput").value.split(",").map(t => t.trim()).filter(t => t),
        rating: numberOrNull("rating"),
        favorite: document.getElementById("favorite").checked,
        ingredients: [...document.querySelectorAll(".ingredient-row")].map(row => ({
            name: row.querySelector(".ing-name").value.trim(),
            quantity: Number(row.querySelector(".ing-quantity").value),
            unit: row.querySelector(".ing-unit").value,
            category: row.querySelector(".ing-category").value
        })),
        steps: document.getElementById("stepsInput").value.split("\n").map(s => s.trim()).filter(s => s)
    };
}

// POST (création) ou PUT (modification), puis affichage de la recette
async function saveRecipe(event) {
    event.preventDefault();
    hideError();
    const recipe = readForm();
    const result = editedId
        ? await sendJson(`${API}/recipes/${editedId}`, "PUT", recipe)
        : await sendJson(`${API}/recipes`, "POST", recipe);
    if (!result.ok) {
        showError(errorText(result));
        return;
    }
    window.location.href = `recipe.html?id=${result.data.id}`;
}
