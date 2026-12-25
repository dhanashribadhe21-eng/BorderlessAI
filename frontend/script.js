console.log("BorderlessAI Frontend Started");

document.querySelector(".login-btn").addEventListener("click", function () {
    alert("Welcome to BorderlessAI!");
});
const API_URL = `${window.BORDERLESS_API_BASE}/api/regulations`;

// Fetch all regulations from backend
async function loadRegulations() {
    try {
        const response = await fetch(API_URL);
        const regulations = await response.json();

        console.log("Regulations from Backend:", regulations);
    } catch (error) {
        console.error("Backend connection failed:", error);
    }
}

loadRegulations();