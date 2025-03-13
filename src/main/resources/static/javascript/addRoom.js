let renovationForm, addRoomButton, roomNameInput, errorMessageLabel, addedRoomsContainer;

document.addEventListener("DOMContentLoaded", () => {
    renovationForm = document.getElementById("renovationForm");
    addRoomButton = document.getElementById("add-room-button");
    roomNameInput = document.getElementById("room-name-input");
    errorMessageLabel = document.getElementById("room-error-message-label");
    addedRoomsContainer = document.getElementById("added-rooms-container");
    addRoomButton.addEventListener("click", () => addRoom())
    roomNameInput.addEventListener("keydown", (event) => {
        if (event.key === 'Enter') {
            event.preventDefault();
            addRoomButton.click();
        }
    })
    init();
})

const init = () => {
    // invalidRenovationRecordDetails, roomName, and roomErrorMessages comes from inline scripts to allow
    // Thymeleaf variables to be accessed in JS
    if (invalidRenovationRecordDetails) {
        for (let i = 1; i < roomNames.length; i++) {
            addRoomElement(roomNames[i], roomErrorMessages[i])
        }

        const modalElement = document.getElementById('renovationForm');
        modalElement.classList.remove('fade');

        const modal = new bootstrap.Modal(modalElement);
        modal.show();
        // add the "fade" class back after the modal has opened so it animates when closed
        setTimeout(() => modalElement.classList.add('fade'), 10);
    }

    // clear the form when the renovation modal is closed
    renovationForm.addEventListener('hidden.bs.modal', () => resetForm());
}

const addRoom = () => {
    const roomName = roomNameInput.value;
    const errorMessage = getRoomNameErrors(roomName);
    if (errorMessage) {
        setError(errorMessage);
        return;
    }
    clearError(); // clear the error in case previously there was an error
    roomNameInput.value = ""; // clear the room name input
    addRoomElement(roomName, undefined);
}

const addRoomElement = (roomName, errorMessage) => {
    // find the template (defined in /templates/fragments/addedRenovationRoomFragment.html) then clone it
    const template = document.getElementById("addedRoomTemplate");
    const container = template.content.cloneNode(true);
    const roomInput = container.querySelector(".room-input");
    const roomErrorMessageLabel = container.querySelector(".room-error-message");

    // set the room name and add an event to remove the room when the delete button is pressed
    roomInput.value = roomName;
    container.querySelector(".room-delete-button").addEventListener("click", () => removeRoom(container))
    if (errorMessage && errorMessage.trim() !== "") {
        roomErrorMessageLabel.innerText = errorMessage;
    } else {
        roomErrorMessageLabel.style.display = 'none'
    }

    addedRoomsContainer.appendChild(container);
}

const removeRoom = (container) => {
    container.remove();
}

/**
 * Displays an error message below the input field.
 * @param message - The error message to display.
 */
const setError = (message) => {
    errorMessageLabel.textContent = message;
    errorMessageLabel.style.display = "block";
}

/**
 * Clears the error message from the display.
 */
const clearError = () => {
    errorMessageLabel.textContent = "";
    errorMessageLabel.style.display = "none";
}

/**
 * Validates the room name input against existing room names and allowed characters.
 * @returns An error message if validation fails, otherwise an empty string.
 */
const getRoomNameErrors = (roomName) => {
    const errors = [];
    const regex = /^[A-Za-z0-9 .'-]+$/
    const existingRooms = Array.from(addedRoomsContainer.querySelectorAll('.room-input'));

    // trim the room name and make it lower case so we don't distinguish between extra whitespace or
    // different capitalization's
    roomName = roomName.trim().toLowerCase();

    if (existingRooms.some((existingRoomName) => existingRoomName.value.trim().toLowerCase() === roomName)) {
        errors.push("Renovation record room name is not unique");
    }
    if (!regex.test(roomNameInput.value)) {
        errors.push("Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
    }
    return errors.length > 0 ? errors.join("\n") : undefined
}

const resetForm = () => {
    renovationForm.querySelectorAll('.alert-danger')
        .forEach((error) => error.style.display = 'none');
    renovationForm.querySelectorAll("input, textarea")
        .forEach((input) => input.value = '')
    renovationForm.querySelector(".char-counter-label").textContent = '0/512';

    while (addedRoomsContainer.lastElementChild) {
        addedRoomsContainer.removeChild(addedRoomsContainer.lastElementChild);
    }
}

