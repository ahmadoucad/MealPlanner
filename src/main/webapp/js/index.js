// Au chargement : liste des tags puis catalogue complet
document.addEventListener("DOMContentLoaded", async () => {
    await loadTags();
    await loadRecipes();
    document.getElementById("filters").addEventListener("submit", (event) => {
        event.preventDefault();
        loadRecipes();
    });
});

// GET /api/tags : remplit la liste déroulante des tags
async function loadTags() {
    const result = await callApi(`${API}/tags`);
    const select = document.getElementById("tag");
    for (const item of result.data || []) {
        const option = document.createElement("option");
        option.value = item.tag;
        option.textContent = `${item.tag} (${item.count})`;
        select.appendChild(option);
    }
}

// GET /api/recipes avec les filtres saisis
async function loadRecipes() {
    hideError();
    const params = new URLSearchParams();
    const q = document.getElementById("q").value.trim();
    const tag = document.getElementById("tag").value;
    const maxTime = document.getElementById("maxTime").value;
    if (q) params.set("q", q);
    if (tag) params.set("tag", tag);
    if (maxTime) params.set("maxTime", maxTime);

    const result = await callApi(`${API}/recipes?${params}`);
    if (!result.ok) {
        showError(errorText(result));
        return;
    }
    renderRecipes(result.data);
}

// Construit une carte par recette
function renderRecipes(recipes) {
    const container = document.getElementById("recipes");
    container.innerHTML = recipes.length === 0 ? "<p>No recipe found.</p>" : "";
    for (const recipe of recipes) {
        const card = document.createElement("article");
        card.className = "card";
        card.innerHTML = `
            <div class="card-header">
                <h3><a href="recipe.html?id=${recipe.id}">${escapeHtml(recipe.title)}</a></h3>
                <button class="icon-btn heart ${recipe.favorite ? "on" : ""}" title="Favorite">&#9829;</button>
            </div>
            <p class="meta">${recipe.duration} min &middot; ${recipe.servings} servings</p>
            <div>${recipe.tags.map(t => `<span class="tag">${escapeHtml(t)}</span>`).join("")}</div>
            <div class="stars"></div>`;

        // Cœur : PATCH du favori
        card.querySelector(".heart").addEventListener("click", () =>
            patchRecipe(recipe.id, { favorite: !recipe.favorite }));

        // Étoiles : PATCH de la note
        const stars = card.querySelector(".stars");
        for (let i = 1; i <= 5; i++) {
            const star = document.createElement("button");
            star.className = "icon-btn star" + (recipe.rating >= i ? " on" : "");
            star.innerHTML = "&#9733;";
            star.title = `${i}/5`;
            star.addEventListener("click", () => patchRecipe(recipe.id, { rating: i }));
            stars.appendChild(star);
        }
        container.appendChild(card);
    }
}

// PATCH /api/recipes/{id} puis rechargement de la liste
async function patchRecipe(id, changes) {
    const result = await sendJson(`${API}/recipes/${id}`, "PATCH", changes);
    if (!result.ok) {
        showError(errorText(result));
        return;
    }
    loadRecipes();
}
