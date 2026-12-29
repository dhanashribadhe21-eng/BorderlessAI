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


// BorderlessAI Scroll Reveal Animation

const revealElements = document.querySelectorAll(
    ".feature-card, .dashboard-card, .risk-card, .dashboard-section, .about-section"
);

revealElements.forEach(element => {
    element.classList.add("reveal");
});

const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
        if (entry.isIntersecting) {
            entry.target.classList.add("active");
            observer.unobserve(entry.target);
        }
    });
}, {
    threshold: 0.15
});

revealElements.forEach(element => {
    observer.observe(element);
});
// Floating particles animation
document.addEventListener("DOMContentLoaded", function () {
    const container = document.getElementById("particles-container");

    if (!container) return;

    for (let i = 0; i < 30; i++) {
        const particle = document.createElement("div");

        particle.classList.add("particle");

        particle.style.left = Math.random() * 100 + "%";
        particle.style.animationDelay = Math.random() * 12 + "s";
        particle.style.animationDuration = (8 + Math.random() * 10) + "s";

        container.appendChild(particle);
    }
});
