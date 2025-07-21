let autocompleteResultsDiv,
    invitationInput,
    autocompleteSuggestionTemplate,
    invitationError,
    invitationErrorMessage,
    addedInviteesDiv,
    addedInviteeTemplate,
    invitationModal, items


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
    autocompleteResultsDiv.innerHTML = ""
    if (query.length < 2 ) {
        return;
    }

    //TODO fetch suggestions from the REST controller here
    // const results = [new User("Jane", "Doe", "jane.doe@gmail.com", null),
    //     new User("Bob", "Smith", "bob.smith@gmail.com", null),
    //     new User("Sophia", "Copley", "sophiacopley@live.com", null),
    //     new User("Susan", "Susanson", "susan@susan.com", null)]

    const resultsFetch = await fetch(`${baseUrl}invitation/user-matching?renovationId=${id}&query=${encodeURIComponent(query)}`)
    console.log(`${baseUrl}invitation/user-matching?renovationId=${id}&query=${encodeURIComponent(query)}`)

    if (!resultsFetch.ok) {
        throw new Error("Failed to fetch suggestions");
    }

    const results = await resultsFetch.json();

    // List to collect divs of autocomplete suggestions
    items = [];

    results.forEach((result, index) => {
        const user = new User(result.firstName, result.lastName, result.email, result.image);
        console.log(user);
        const templateClone = autocompleteSuggestionTemplate.content.cloneNode(true)
        templateClone.querySelector(".user-badge-template-image").src = user.image || '/test/images/PlaceholderIcon.png';
        templateClone.querySelector(".user-badge-template-name").textContent = user.fname + ' ' + user.lname;
        const userBadgeDiv = templateClone.querySelector(".user-badge-template-div")

        items.push(userBadgeDiv);

        userBadgeDiv.setAttribute("tabindex", "-1"); //Make div focusable

        userBadgeDiv.onclick = () => {
            addToInviteList(user.email, user.fname + ' ' + user.lname, user.image, true)
        }

        userBadgeDiv.addEventListener("keydown", (e) => {
                currentFocusIndex = autocompleteKeyBehaviour(e, items, currentFocusIndex, () => addButtonClicked())
            });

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
        invitationError.style.display = "block"
        invitationErrorMessage.textContent = "Email address must be in the form 'jane@doe.nz'";
        invitationInput.classList.add("error")
    } else {
        addToInviteList(invitationInput.value, invitationInput.value, null, false)
    }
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




