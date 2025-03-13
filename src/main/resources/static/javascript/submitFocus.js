/**
 * Ensures when nameInput is in focus if enter is pressed submit/create button is clicked
 */

document.addEventListener('DOMContentLoaded', () => {
    const roomNameInput = document.getElementById("room-name-input");
    const addRoomButton = document.getElementById("add-room-button");
    roomNameInput.addEventListener('keydown', function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            addRoomButton.click();
        }
    })
})