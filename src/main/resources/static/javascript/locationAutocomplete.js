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
    console.log(data)
    const resultsDiv = document.getElementById("results");

    resultsDiv.innerHTML = "";

    data.features.forEach(location => {
        const p = document.createElement("p");
        p.textContent = location.properties.full_address;
        p.onclick = () => {

            // Extract details
            const context = location.properties.context
            // const getContextValue = (idPrefix) => {
            //     const ctx = context.find(c => c.id.startsWith(idPrefix));
            //     return ctx ? ctx.text : '';
            // };
            document.getElementById("streetAddress").value = context.address.name

            document.getElementById("postcode").value = context.postcode.name
            document.getElementById("country").value = context.country.name

            let suburb = context.locality.name; // Check for locality (suburb)
            let city = context.place.name;     // Check for place (city)

            if (!suburb) {
                // If no suburb found, try using district
                suburb = context.district.name;
            }

            if (!city) {
                // If no city found, try using district
                city = context.district.name;
            }

            document.getElementById("suburb").value = suburb;
            document.getElementById("city").value = city;

            resultsDiv.innerHTML = "";
        };
        resultsDiv.appendChild(p);
    });
}