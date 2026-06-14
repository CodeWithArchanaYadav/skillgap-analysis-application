export function initTextareaCounters() {
    document.querySelectorAll("textarea[data-counter]").forEach((textarea) => {
        const counter = document.querySelector(textarea.dataset.counter);

        if (!counter) {
            return;
        }

        const update = () => {
            counter.textContent = `${textarea.value.length} characters`;
        };

        textarea.addEventListener("input", update);
        update();
    });
}
