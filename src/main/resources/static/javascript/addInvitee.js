let autocompleteResultsDiv,
    invitationInput,
    autocompleteSuggestionTemplate,
    invitationError,
    invitationErrorMessage,
    addedInviteesDiv,
    addedInviteeTemplate,
    invitationModal


function User(fname, lname, email, image) {
    this.fname = fname
    this.lname = lname
    this.email = email
    this.image = image
}

/**
 * Get all html elements and templates for adding invitees
 */
document.addEventListener("DOMContentLoaded", () => {
    autocompleteResultsDiv = document.getElementById('autocomplete-results-div')
    invitationInput = document.getElementById('invitation-input')
    addedInviteesDiv = document.getElementById('added-invitees-div')

    autocompleteSuggestionTemplate = document.getElementById("user-badge-template")
    addedInviteeTemplate = document.getElementById("invitee-badge-template")

    invitationError = document.getElementById("invitation-error")
    invitationErrorMessage = document.getElementById("invitation-error-message")

    invitationModal = document.getElementById("inviteModal" + id)
    invitationModal.addEventListener('hidden.bs.modal', function (e) {
        clearErrors()
        clearInput()
        addedInviteesDiv.innerHTML = ""
    })

    autocompleteKeyBehaviour(invitationInput, autocompleteResultsDiv, ".user-badge-template-div", () => addInviteeManually())


})



/**
 * Function for general autocomplete key behaviour
 * @param inputBox The input box where autocomplete results are coming from
 * @param resultsDiv the div that contains all the autocomplete results
 * @param resultsItemSelector the .class-name selector of individual autocomplete results
 * @param manualInputFunction the function to be invoked when the user manually enters input i.e. equivalent to user
 * typing in something and pressing add rather than choosing an autocomplete result
 */
function autocompleteKeyBehaviour(inputBox, resultsDiv, resultsItemSelector, manualInputFunction) {
    let currentFocusIndex = -1
    // ChatGPT assisted in creating the tabbing and entering functionality

    function updateHighlight(items) {
        items.forEach((item, index) => {
            item.classList.toggle("invitation-autocomplete-active", index === currentFocusIndex);
        });
    }

    inputBox.addEventListener("keydown", function (e) {
        const items = resultsDiv.querySelectorAll(resultsItemSelector);
        if (e.key === "ArrowDown" || e.key === "Tab") {
            e.preventDefault()
            currentFocusIndex++;
            if (currentFocusIndex >= items.length) {
                currentFocusIndex = 0; // Wrap around back to first suggestion
            }
            updateHighlight(items);

        } else if (e.key === "ArrowUp") {
            currentFocusIndex--;
            if (currentFocusIndex < 0) {
                currentFocusIndex = items.length - 1; // Wrap around back to last suggestion
            }
            updateHighlight(items);
            e.preventDefault()
        } else if (e.key === "Enter") {
            if (currentFocusIndex > -1) {
                items[currentFocusIndex].click();
            } else {
                manualInputFunction()
            }
            currentFocusIndex = -1
            e.preventDefault()
        }
    });
}




/**
 * Fetches suggestions from the rest controller if required, and adds results to the autocomplete div
 * @returns {Promise<void>}
 */
async function fetchSuggestedInvitees() {
    const query = invitationInput.value
    autocompleteResultsDiv.innerHTML = ""
    if (query.length < 3 ) {
        return;
    }

    //TODO fetch suggestions from the REST controller here
    const results = [new User("Jane", "Doe", "jane.doe@gmail.com", null),
        new User("Bob", "Smith", "bob.smith@gmail.com", null),
        new User("Sophia", "Copley", "sophiacopley@live.com", null),
        new User("Susan", "Susanson", "susan@susan.com", null)]


    results.forEach((result, index) => {
        const templateClone = autocompleteSuggestionTemplate.content.cloneNode(true)
        templateClone.querySelector(".user-badge-template-image").src = result.image || '/test/images/PlaceholderIcon.png';
        templateClone.querySelector(".user-badge-template-name").textContent = result.fname + ' ' + result.lname;
        const userBadgeDiv = templateClone.querySelector(".user-badge-template-div")

        userBadgeDiv.onclick = () => {
            addToInviteList(result.email, result.fname + ' ' + result.lname, result.image, true)
        }
        autocompleteResultsDiv.appendChild(templateClone);
    }
    )
}

/**
 * Invoked when the "Add" button is pressed
 * Validates the email input, if the email is valid, the email is added to the invitee list and div.
 * If the email is invalid, and error message is shown
 */
function addInviteeManually() {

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




