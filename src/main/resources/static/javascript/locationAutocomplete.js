/*
    Method to fetch and present location suggestions to the user by
    reaching the /autocomplete endpoint which makes requests to mapbox api.

    Code modified from Chat GPT
*/

async function fetchSuggestions() {
    const entryBox = document.getElementById("streetAddress")
    const query = entryBox.value;
    if (query.length < 3) {
        return;
    }
    document.getElementById("results").display = "block"

    //Not a long term solution but should work for now
    const contextPath = window.location.pathname.split('/')[1] === "test" ? window.location.pathname.split('/')[1]   : ''

    const response = await fetch("/" + contextPath + "/" + "autocomplete?query=" + encodeURIComponent(query));
    const data = await response.json();
    const resultsDiv = document.getElementById("results");


    resultsDiv.innerHTML = "";

    if (!data.features || data.features.length === 0) {
        const noResultMessage = document.createElement("p");
        noResultMessage.textContent = "No locations found.";
        noResultMessage.style.fontStyle = "italic";
        noResultMessage.style.color = "gray";
        resultsDiv.appendChild(noResultMessage);
        return;
    }

    data.features.forEach(location => {
        const p = document.createElement("p");
        p.textContent = location.properties.full_address;
        p.onclick = () => {

            const context = location.properties.context;

            if ("address" in context) {
                document.getElementById("streetAddress").value = context.address.name
            } else if ("street" in context) {
                document.getElementById("streetAddress").value = context.street.name
            } else {
                document.getElementById("streetAddress").value = ""
            }

            if ("postcode" in context) {
                document.getElementById("postcode").value = context.postcode.name
            }
            else {
                document.getElementById("postcode").value = ""
            }

            if ("country" in context) {
                document.getElementById("country").value = context.country.name
            } else {
                document.getElementById("country").value = ""
            }

            if("region" in context) {
                document.getElementById("region").value = context.region.name;
            } else {
                document.getElementById("region").value = "";
            }

            if (!("locality" in context)) {
                // If no suburb found, try using district
                if ("district" in context) {
                    document.getElementById("suburb").value = context.district.name
                } else {
                    document.getElementById("suburb").value = ""
                }
            } else {
                document.getElementById("suburb").value = context.locality.name;
            }

            if (!("place" in context)) {
                // If no suburb found, try using district
                if ("district" in context) {
                    document.getElementById("city").value = context.district.name
                } else {
                    document.getElementById("city").value = ""
                }
            } else {
                document.getElementById("city").value = context.place.name;
            }

            resultsDiv.innerHTML = "";


        };
        resultsDiv.appendChild(p);
    });

    entryBox.addEventListener('focus', () => {
        if (query.length >= 3) {
            resultsDiv.style.display = "block";
        }
    })

    // This is not from ChatGPT
    document.addEventListener('click', (event) => {
        if (entryBox.contains(event.target) || resultsDiv.contains(event.target)) {
            return;
        }

        resultsDiv.style.display = "none";
    })


}
