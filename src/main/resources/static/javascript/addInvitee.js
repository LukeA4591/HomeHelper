let autocompleteResultsDiv,
    invitationInput,
    autocompleteSuggestionTemplate,
    invitationError,
    invitationErrorMessage,
    addedInviteesDiv,
    addedInviteeTemplate,
    invitationModal, items, autocompleteResults


function User(fname, lname, email, image) {
    this.fname = fname
    this.lname = lname
    this.email = email
    this.image = image
}
let currentFocusIndex = -1;

/**
 * Get all html elements and templates for adding invitees
 */
document.addEventListener("DOMContentLoaded", () => {
    // Load HTML elements
    autocompleteResultsDiv = document.getElementById('autocomplete-results-div')
    invitationInput = document.getElementById('invitation-input')
    invitationInput.value = "" // Clear input on page reload
    addedInviteesDiv = document.getElementById('added-invitees-div')
    invitationModal = document.getElementById("inviteModal" + id)

    // Load HTML templates
    autocompleteSuggestionTemplate = document.getElementById("user-badge-template")
    addedInviteeTemplate = document.getElementById("invitee-badge-template")

    // Load error elements
    invitationError = document.getElementById("invitation-error")
    invitationErrorMessage = document.getElementById("invitation-error-message")

    // Add event listeners
    invitationModal.addEventListener('hidden.bs.modal', function (e) {
        clearErrors()
        clearInput()
        addedInviteesDiv.innerHTML = ""
    })
    invitationInput.addEventListener("keydown", function (e)  {
        currentFocusIndex = autocompleteKeyBehaviour(e, items, currentFocusIndex, () => addButtonClicked())
    })

})



/**
 * Fetches suggestions from the rest controller if required, and adds results to the autocomplete div
 * @returns {Promise<void>}
 */
async function fetchSuggestedInvitees() {
    const query = invitationInput.value
    if (query.length < 2) {
        autocompleteResultsDiv.innerHTML = ""
        return;
    }

    const resultsFetch = await fetch(`${baseUrl}invitation/user-matching?renovationId=${id}&search=${encodeURIComponent(query)}`)

    if (!resultsFetch.ok) {
        throw new Error("Failed to fetch suggestions");
    }

    autocompleteResults = await resultsFetch.json();
    autocompleteResultsDiv.innerHTML = ""

    // List to collect divs of autocomplete suggestions
    items = [];

    // This snippet was GPT generated, used to get the already invited emails
    const alreadyInvitedEmails = new Set(
        Array.from(addedInviteesDiv.querySelectorAll(".invitation-input"))
            .map(input => input.value.trim().toLowerCase())
    );

    autocompleteResults.forEach((result, index) => {
        if (alreadyInvitedEmails.has(result.email.trim().toLowerCase())) {
            return;
        }

        const user = new User(result.firstName, result.lastName, result.email, result.image);

        const templateClone = autocompleteSuggestionTemplate.content.cloneNode(true)
        templateClone.querySelector(".user-badge-template-image").src = user.image || '/test/images/PlaceholderIcon.png';
        templateClone.querySelector(".user-badge-template-name").textContent = user.fname + ' ' + user.lname;
        const userBadgeDiv = templateClone.querySelector(".user-badge-template-div")

        items.push(userBadgeDiv);
        userBadgeDiv.setAttribute("tabindex", "-1"); //Make div focusable
        userBadgeDiv.addEventListener("keydown", (e) => {
            currentFocusIndex = autocompleteKeyBehaviour(e, items, currentFocusIndex, () => addButtonClicked())
        });

        //TODO: invited members are not detected to be disabled

        if (result.member || result.invited) {
            const statusSpan = document.createElement('span');
            if (result.member) {
                statusSpan.textContent = user.fname + ' ' + user.lname + ' is already a member';
            } else {
                statusSpan.textContent = user.fname + ' ' + user.lname + ' already has a pending invitation';
            }
            statusSpan.classList.add("autocomplete-disabled-message");

            userBadgeDiv.appendChild(statusSpan);
            userBadgeDiv.style.pointerEvents = "none";
            userBadgeDiv.style.opacity = "0.5";
            userBadgeDiv.classList.add("disabled");
            userBadgeDiv.onclick = () => {};
        } else {
            userBadgeDiv.onclick = () => {
                addToInviteList(user.email, user.fname + ' ' + user.lname, user.image, true)
            }
        }
        autocompleteResultsDiv.appendChild(templateClone);
    })
}

/**
 * Invoked when the "Add" button is pressed
 * Validates the email input, if the email is valid, the email is added to the invitee list and div.
 * If the email is invalid, and error message is shown
 */
function addButtonClicked() {
    // If focused on an autocomplete suggestion, simulate clicking on that user
    if (document.activeElement.classList.contains("user-badge-template-div")) {
        document.activeElement.click()
        return;
    }

    // If focused on the input box, validate email manually
    const emailRegex = /^\w+([\-+.'']\w+)*@\w+([\-\.]\w+)*\.([A-Za-z]{2,})$/;
    const email = invitationInput.value
    document.getElementById('autocomplete-results-div').innerHTML = "";

    if (!emailRegex.test(email)) {
        addError("Email address must be in the form 'jane@doe.nz'");
    } else if (isEmailInAddedInvitees(email) || isEmailInMemberList(email) || isEmailInPendingInvitationList(email)) {
        addError("User with email address " + email + " has already been invited");
    } else {

        for (const result of autocompleteResults) {
            if (result.email.trim().toLowerCase() === invitationInput.value.trim().toLowerCase()) {
                addToInviteList(invitationInput.value, result.firstName + ' ' + result.lastName,
                    null, true)
                return;

            }
        }
        addToInviteList(invitationInput.value, invitationInput.value, null, false)
    }
}

/**
 * Adds an error message to the invitation input
 *
 * @param errorMessage
 */
function addError(errorMessage) {
    invitationError.style.display = "block";
    invitationErrorMessage.textContent = errorMessage;
    invitationInput.classList.add("error");
}

/**
 * Clears Invitation Error Message
 */
function clearErrors() {
    invitationError.style.display = "none"
    invitationErrorMessage.textContent = "";
    invitationInput.classList.remove("error")
}

/**
 * Clear input from invitation input box, including autocomplete results
 */
function clearInput() {
    autocompleteResultsDiv.innerHTML = "";
    invitationInput.value = "";

    // Focus back on the input box
    currentFocusIndex = -1;
    invitationInput.focus()
}

/**
 * Adds a new invitee badge to the added invitees div
 * @param email the email associated with the user
 * @param displayName the display name: email if the user is entered manually, first and last name if the user is recognised
 * @param image the profile pic of the user or the default profile picture
 * @param recognised boolean if the user is recognised or not
 */
function addToInviteList(email, displayName, image, recognised) {
    const addedInviteeTemplateClone = addedInviteeTemplate.content.cloneNode(true)
    addedInviteeTemplateClone.querySelector(".invitee-badge-template-image").src = image || '/test/images/PlaceholderIcon.png';
    addedInviteeTemplateClone.querySelector(".invitee-badge-template-name").textContent = displayName;
    addedInviteeTemplateClone.querySelector(".invitation-input").value = email;

    // Add warning for manually entered emails
    if (recognised) {
        addedInviteeTemplateClone.querySelector(".warning-container").style.display = "none"
    } else {
        addedInviteeTemplateClone.querySelector(".warning-container").style.display = "block"
        addedInviteeTemplateClone.querySelector(".warning-label").textContent = "You haven't interacted with this user before"
    }

    // x delete button functionality
    addedInviteeTemplateClone.querySelector("#remove-invitee-button").onclick = function() { this.closest(".invitee-badge-container").remove()}

    addedInviteesDiv.appendChild(addedInviteeTemplateClone);
    clearInput()
    clearErrors()
}

/**
 * Checks if a given email has already been added to the invite list
 *
 * @param email        The email to check
 * @returns {boolean}  True if email is already in the list, false otherwise
 */
function isEmailInAddedInvitees(email) {
    const currentInvitees = addedInviteesDiv.querySelectorAll(".invitation-input");
    for (const invitee of currentInvitees) {
        if (invitee.value.trim().toLowerCase() === email.trim().toLowerCase()) {
            return true;
        }
    }
    return false;
}

/**
 * Checks if an email is associated with a member of the renovation
 */
function isEmailInMemberList(email) {
    for (const result of autocompleteResults) {
        if (result.email.trim().toLowerCase() === email.trim().toLowerCase() && result.member) {
            return true
        }
    }
    return false;
}

/**
 * Checks if an email is associated with a member of the renovation
 */
function isEmailInPendingInvitationList(email) {
    for (const result of autocompleteResults) {
        if (result.email.trim().toLowerCase() === email.trim().toLowerCase() && result.invited) {
            return true
        }
    }
    //This can only find pending invitations of recognised
    return false;
}





