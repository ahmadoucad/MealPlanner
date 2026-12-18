// Jours et repas de la semaine
const DAYS = ["monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"];
const MEALS = ["lunch", "dinner"];

// Au chargement : recettes du catalogue puis menu courant
document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("clear").addEventListener("click", clearMenu);
    const recipes = await callApi(`${API}/recipes`);
    const menu = await callApi(`${API}/menu`);
    if (!recipes.ok || !menu.ok) {
        showError("Unable to load the menu");
        return;
    }
    renderMenu(recipes.data, menu.data);
});

// Construit le tableau : une liste déroulante et un nombre de personnes par créneau
function renderMenu(recipes, menu) {
    document.getElementById("week").textContent = menu.week;
    const body = document.getElementById("menu");
    body.innerHTML = "";
    for (const day of DAYS) {
        const row = document.createElement("tr");
        row.innerHTML = `<th>${day}</th>`;
        for (const meal of MEALS) {
            const slot = menu.slots.find(s => s.day === day && s.meal === meal);
            const cell = document.createElement("td");
            cell.innerHTML = `
                <div class="slot">
                    <select>
                        <option value="">-</option>
                        ${recipes.map(r => `<option value="${r.id}" ${slot && slot.recipeId === r.id ? "selected" : ""}>${escapeHtml(r.title)}</option>`).join("")}
                    </select>
                    <input type="number" min="1" value="${slot ? slot.servings : 2}" title="Servings">
                </div>`;
            const select = cell.querySelector("select");
            const servings = cell.querySelector("input");
            select.addEventListener("change", () => saveSlot(day, meal, select.value, servings.value));
            servings.addEventListener("change", () => {
                if (select.value) saveSlot(day, meal, select.value, servings.value);
            });
            row.appendChild(cell);
        }
        body.appendChild(row);
    }
}

// PUT /api/menu/{day}/{meal} si une recette est choisie, DELETE sinon
async function saveSlot(day, meal, recipeId, servings) {
    hideError();
    const url = `${API}/menu/${day}/${meal}`;
    const result = recipeId
        ? await sendJson(url, "PUT", { recipeId: Number(recipeId), servings: Number(servings) })
        : await callApi(url, { method: "DELETE" });
    if (!result.ok && result.status !== 404) {
        showError(errorText(result));
    }
}

// DELETE /api/menu : vide toute la semaine
async function clearMenu() {
    if (!window.confirm("Clear the whole week?")) {
        return;
    }
    const result = await callApi(`${API}/menu`, { method: "DELETE" });
    if (result.status === 204) {
        window.location.reload();
    } else {
        showError(errorText(result));
    }
}
