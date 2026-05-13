document.addEventListener("click", function (event) {
    const confirmButton = event.target.closest("[data-confirm]");
    if (!confirmButton) {
        return;
    }
    const message = confirmButton.getAttribute("data-confirm") || "Are you sure?";
    if (!window.confirm(message)) {
        event.preventDefault();
    }
});

document.addEventListener("change", function (event) {
    const input = event.target;
    if (!input.matches("[data-submit-on-change]")) {
        return;
    }
    const form = input.closest("form");
    if (form) {
        form.submit();
    }
});
