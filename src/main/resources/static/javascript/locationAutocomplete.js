/*
    Method to fetch and present location suggestions to the user by
    reaching the /autocomplete endpoint which makes requests to mapbox api.

    Code modified from Chat GPT
*/

async function fetchSuggestions() {
    const query = document.getElementById("streetAddress").value;
    if (query.length < 3) {
        return;
    }
    document.getElementById("results").display = "block"
    const response = await fetch(`/autocomplete?query=${encodeURIComponent(query)}`);
    const data = await response.json();
    const resultsDiv = document.getElementById("results");

    resultsDiv.innerHTML = "";

    data.features.forEach(place => {
        const p = document.createElement("p");
        p.textContent = place.place_name;
        p.onclick = () => {

            document.getElementById("streetAddress").value = `${place.address || ''} ${place.text}`.trim();
            // Extract details
            const context = place.context || [];
            const getContextValue = (idPrefix) => {
                const ctx = context.find(c => c.id.startsWith(idPrefix));
                return ctx ? ctx.text : '';
            };

            document.getElementById("postcode").value = getContextValue("postcode");
            document.getElementById("country").value = getContextValue("country");

            let suburb = getContextValue("locality"); // Check for locality (suburb)
            let city = getContextValue("place");     // Check for place (city)

            if (!suburb) {
                // If no suburb found, try using district
                suburb = getContextValue("district");
            }

            if (!city) {
                // If no city found, try using district
                city = getContextValue("district");
            }

            document.getElementById("suburb").value = suburb;
            document.getElementById("city").value = city;

            resultsDiv.innerHTML = "";
        };
        resultsDiv.appendChild(p);
    });
}