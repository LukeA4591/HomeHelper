let createChannelButton, channelNameInput, channelNameForm, channelNameErrorText, channelErrorDiv, newChannelModal;

const CHANNEL_NAME_EMPTY_MESSAGE = "Channel name cannot be empty";
const INVALID_CHANNEL_NAME_MESSAGE = "Channel name must only include letters, numbers, spaces, " +
    "dots, hyphens, or apostrophes, and must contain at least one letter or number";
const CHANNEL_NAME_TOO_LONG_MESSAGE = "Channel name must be 64 characters or less";
const CHANNEL_NAME_ALREADY_EXISTS_MESSAGE = "A channel with this name already exists";
const CHANNEL_NAME_MAX_LENGTH = 64;
const nameRegex = /^(?=.*[\p{L}\p{N}])[\p{L}\p{N} .'-]+$/u;

document.addEventListener('DOMContentLoaded', () => {
    createChannelButton = document.getElementById("create-channel");
    channelNameInput = document.getElementById("new-channel-input");
    channelNameForm = document.getElementById("new-channel-form");
    channelNameErrorText = document.getElementById("channel-error-message");
    channelErrorDiv = document.getElementById("channel-error");
    newChannelModal = document.getElementById("newChannelModal");

    clearErrors();

    newChannelModal.addEventListener('hidden.bs.modal', () => {
        clearErrors();
        if (channelNameInput) channelNameInput.value = "";
    });
});

function onCreateClicked() {
    clearErrors();
    const nameInput = channelNameInput.value.trim().toLowerCase();

    // Validation
    if (nameInput === "") {
        showErrors(CHANNEL_NAME_EMPTY_MESSAGE);
    } else if (nameInput.length > CHANNEL_NAME_MAX_LENGTH) {
        showErrors(CHANNEL_NAME_TOO_LONG_MESSAGE);
    } else if (!nameRegex.test(nameInput)) {
        showErrors(INVALID_CHANNEL_NAME_MESSAGE);
    }

    channelNamesList.forEach((channelName) => {
        channelName = channelName.trim().toLowerCase();
        if (nameInput === channelName) {
            showErrors(CHANNEL_NAME_ALREADY_EXISTS_MESSAGE);
        }
    });

    // Submit the form if all validation is passed
    if (!channelNameInput.classList.contains("error")) {
        channelNameForm.submit();
    }
}

function showErrors(errorMessage) {
    channelErrorDiv.style.display = "block";
    channelNameErrorText.textContent = errorMessage;
    channelNameInput.classList.add("error");
}

function clearErrors() {
    channelErrorDiv.style.display = "none"
    channelNameErrorText.textContent = "";
    channelNameInput.classList.remove("error")
}