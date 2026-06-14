export function initThemeToggle() {
    const themeToggle = document.querySelector("#themeToggle");
    const savedTheme = localStorage.getItem("skillgap-theme") || "dark";

    document.documentElement.dataset.theme = savedTheme;

    if (!themeToggle) {
        return;
    }

    updateThemeLabel(themeToggle, savedTheme);

    themeToggle.addEventListener("click", () => {
        const nextTheme = document.documentElement.dataset.theme === "light" ? "dark" : "light";
        document.documentElement.dataset.theme = nextTheme;
        localStorage.setItem("skillgap-theme", nextTheme);
        updateThemeLabel(themeToggle, nextTheme);
    });
}

function updateThemeLabel(button, activeTheme) {
    button.textContent = activeTheme === "light" ? "Dark Mode" : "Light Mode";
}
