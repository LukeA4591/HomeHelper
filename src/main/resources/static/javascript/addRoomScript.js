/* Allows for dynamic adding of rooms, ChatGPT used to translate from JQuery to without use of JQuery */
document.addEventListener('DOMContentLoaded', () => {
    const addRoomBtn = document.querySelector(".addRoomBtn");
    const roomNameInput = document.getElementById("roomName");
    const errorMessage = document.getElementById("addRoomError");

    addRoomBtn.addEventListener("click",  (e) => {
        e.preventDefault();
        if (roomNameInput.value === "") {
            showError("Renovation record room name cannot be empty");
            return;
        }

        const errors = getRoomNameErrors();
        if (errors !== "") {
            showError(errors);
            return;
        }
        // Clear error message if no duplicate
        clearError();
        addRoom(roomNameInput);
    });

    /**
     * Handles the click event on the "Remove Room" button inside the showItem container.
     */
    document.getElementById("showItem").addEventListener('click',  (e) => {
        if (e.target && e.target.classList.contains('removeRoomBtn')) {
            e.preventDefault();
            const row = e.target.closest('.row');
            row.remove();
        }
    });

    /**
     * Displays an error message below the input field.
     * @param message - The error message to display.
     */
    function showError(message) {
        errorMessage.textContent = message;
        errorMessage.style.display = "block";
    }

    /**
     * Clears the error message from the display.
     */
    function clearError() {
        errorMessage.textContent = "";
        errorMessage.style.display = "none";
    }

    /**
     * Validates the room name input against existing room names and allowed characters.
     * @returns An error message if validation fails, otherwise an empty string.
     */
    function getRoomNameErrors() {
        let errors = [];
        const regex = /^[\p{L}\p{N} .,'-]+$/u;
        const existingRooms = Array.from(document.querySelectorAll('input[name="roomName\\[\\]"]'));

        for (let i = 1; i < existingRooms.length; i++) {
            let room = existingRooms[i];
            if (room.value.trim().toLowerCase() === roomNameInput.value.trim().toLowerCase()) {
                errors.push("Renovation record room name is not unique");
            }
        }
        if (!regex.test(roomNameInput.value)) {
            errors.push("Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        }
        //Could add validation for how long the name is, but this is not in product backlog
        return errors.join("\n");
    }

    /**
     * Adds a new room input field dynamically to the DOM.
     * @param roomNameInput - The input field containing the room name.
     */
    function addRoom( roomNameInput ){
        const submitButton = document.getElementById("submitButton");
        const newRoomInput = document.createElement("div");
        newRoomInput.classList.add("row", "input-row");

        newRoomInput.innerHTML = `
            <div class="col-md-8 mb-3">
                <input type="text" name="roomName[]" class="form-control" value="${roomNameInput.value}" readonly 
                style="background-color: transparent;
                border: none;
                pointer-events: none;">
            </div>
            <div class="col-md-4 mb-3 d-grid">
                <button type="button" class="button button-red removeRoomBtn">Delete</button>
            </div>
            <div class="alert alert-danger mt-3 w-100" role="alert" style="display: none;"></div>
        `;
        const showItem = document.getElementById("showItem");
        roomNameInput.value = ""
        roomNameInput.focus(); // takes focus off new text box
        roomNameInput.focus(); // adds cursor back into the add one
        submitButton.focus(); // puts focus on submit button
        showItem.appendChild(newRoomInput);
    }

/**
 * Ensures when roomName entry has focus when enter is pressed addRoomButton is clicked
 */
    const roomName = document.getElementById("roomName");
    const addRoomButton = document.getElementById("addRoomButton")
    roomName.addEventListener('keydown', function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            addRoomButton.click();
        }
    })
});

