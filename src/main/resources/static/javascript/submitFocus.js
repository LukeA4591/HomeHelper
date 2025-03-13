/**
 * Ensures when nameInput is in focus if enter is pressed submit/create button is clicked
 */

document.addEventListener('DOMContentLoaded', () => {
    const nameInput = document.getElementById("nameInput");
    const submitButton = document.getElementById("submitButton");
    nameInput.addEventListener('keydown', function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            submitButton.click();
        }
    })
})