
document.addEventListener("DOMContentLoaded", function () {

    const operationRadios = document.querySelectorAll(
        'input[name="operation"]'
    );

    const addButton = document.getElementById("addButton");
    const editButtons = document.querySelectorAll(".edit-button");

    function updateOperationButtons() {

        const selectedOperation = document.querySelector(
            'input[name="operation"]:checked'
        );

        const operation = selectedOperation
            ? selectedOperation.value
            : null;

        addButton.disabled = operation !== "add";

        editButtons.forEach(function (button) {
            button.disabled = operation !== "edit";
        });
    }

    operationRadios.forEach(function (radio) {
        radio.addEventListener("change", updateOperationButtons);
    });

    addButton.addEventListener("click", function () {
        if (!addButton.disabled) {
            window.location.href = addButton.dataset.url;
        }
    });

    editButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            if (!button.disabled) {
                window.location.href = button.dataset.url;
            }
        });
    });

});
