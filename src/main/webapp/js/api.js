// URL de base du service web (relative à la page)
const API = "api";

// Envoie une requête au service et renvoie { status, data } (data = JSON ou null)
async function callApi(url, options = {}) {
    const response = await fetch(url, options);
    let data = null;
    const type = response.headers.get("Content-Type") || "";
    if (type.includes("application/json")) {
        data = await response.json();
    }
    return { status: response.status, ok: response.ok, data };
}

// Requête avec un corps JSON (POST, PUT, PATCH)
function sendJson(url, method, body) {
    return callApi(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
}

// Affiche le message d'erreur renvoyé par le service
function showError(message) {
    const box = document.getElementById("error");
    box.textContent = message;
    box.classList.remove("hidden");
}

// Masque le message d'erreur
function hideError() {
    document.getElementById("error").classList.add("hidden");
}

// Message lisible à partir d'une réponse en erreur
function errorText(result) {
    return result.data && result.data.message ? result.data.message : "Error " + result.status;
}

// Paramètre de l'URL de la page (ex. id dans recipe.html?id=4)
function pageParam(name) {
    return new URLSearchParams(window.location.search).get(name);
}

// Protège un texte avant de l'insérer dans du HTML
function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text == null ? "" : String(text);
    return div.innerHTML;
}

// Quantité + unité, ex. "200 g" ou "2"
function formatQuantity(ingredient) {
    const quantity = Number.isInteger(ingredient.quantity) ? ingredient.quantity : ingredient.quantity.toString();
    return ingredient.unit ? quantity + " " + ingredient.unit : String(quantity);
}
