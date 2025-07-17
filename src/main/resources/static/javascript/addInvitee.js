

async function fetchSuggestedInvitees() {
    const autocompleteResultsDiv = document.getElementById('autocomplete-results-div')
    const invitationInput = document.getElementById('invitation-input')
    const query = invitationInput.value
    if (query.length < 3 ) {
        return;
    }

    const results = ["Jane Doe", "bob.smith@gmail.com", "sophiacopley@live.com", "Susan Susanson"]

    results.forEach(result => {
        const p = document.createElement("p");
        //TODO add on click for each of these
        p.textContent = result;
        autocompleteResultsDiv.appendChild(p);
    }
    )
}

// drop down with names in it
// badges with names in it
