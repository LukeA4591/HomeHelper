function User(fname, lname, email, image) {
    this.fname = fname
    this.lname = lname
    this.email = email
    this.image = image
}

async function fetchSuggestedInvitees() {
    const addedInviteesDiv = document.getElementById('added-invitees-div')
    const autocompleteResultsDiv = document.getElementById('autocomplete-results-div')
    const invitationInput = document.getElementById('invitation-input')
    const query = invitationInput.value
    autocompleteResultsDiv.innerHTML = ""
    if (query.length < 3 ) {
        return;
    }

    const results = [new User("Jane", "Doe", "jane.doe@gmail.com", null),
        new User("Bob", "Smith", "bob.smith@gmail.com", null),
        new User("Sophia", "Copley", "sophiacopley@live.com", null),
        new User("Susan", "Susanson", "susan@susan.com", null)]

    const template = document.getElementById("user-badge-template")

    results.forEach(result => {
        const templateClone = template.content.cloneNode(true)
        templateClone.querySelector(".user-badge-template-image").src = result.image || '/test/images/PlaceholderIcon.png';
        templateClone.querySelector(".user-badge-template-name").textContent = result.fname + ' ' + result.lname;
        const userBadgeDiv = templateClone.querySelector(".user-badge-template-div")
        userBadgeDiv.onclick = () => {
            addedInviteesDiv.appendChild(userBadgeDiv);
            autocompleteResultsDiv.innerHTML = "";
            invitationInput.value = "";
            // TODO append to a list that can be received by the controller
        }
        autocompleteResultsDiv.appendChild(templateClone);
    }
    )
}

// drop down with names in it
// badges with names in it
