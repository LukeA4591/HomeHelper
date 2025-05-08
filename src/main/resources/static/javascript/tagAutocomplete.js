// grab references
const input = document.getElementById("tagSearch");
const datalist = document.getElementById("tagSuggestions");

// throttle how often we call the backend
let timeoutId;
input.addEventListener("input", () => {
    clearTimeout(timeoutId);
    const q = input.value.trim();
    if (q.length < 1) {
        datalist.innerHTML = "";
        return;
    }
    // debounce by 250ms
    timeoutId = setTimeout(fetchTagSuggestions, 250);
});

async function fetchTagSuggestions() {
    const q = input.value.trim();
    if (!q) return;

    try {
        // TODO: URL wont work in Prod need regex instead of /test/ cba fixing this rn
        const resp = await fetch(`/test/tagAutoComplete?tag=${encodeURIComponent(q)}`);
        if (!resp.ok) throw new Error("Network error");
        const tags = await resp.json();  // e.g. ["Home","House","Holiday"]

        // clear old options
        datalist.innerHTML = "";

        // populate new ones
        tags.forEach(tag => {
            const opt = document.createElement("option");
            opt.value = tag;
            datalist.appendChild(opt);
        });

    } catch (err) {
        console.error("Autocomplete failed:", err);
    }
}
