const input = document.getElementById('tagSearch');
const form = document.getElementById('searchForm');
const outsideDiv = document.getElementById('outsideDiv');
const searchBar = document.querySelector('.search-bar');

// Stop enter from submitting search form if search string is empty
form.addEventListener("keydown", function (e) {
    if (e.key === 'Enter' && input.value.trim().length === 0) {
        e.preventDefault();
        errorMessage();
    }
});

// If search string is not empty submit the form otherwise show error
function searchButtonPressed() {
    let searchString = document.getElementById('tagSearch').value.trim();
    if (searchString.length !== 0) {
        form.submit();
    } else {
        errorMessage();
    }
}

// Display error message, highlight search bar red and show red error message below with error string
function errorMessage() {
    closeError();
    outsideDiv.classList.add('emptySearchError');
    const container = document.createElement('div');
    container.className = 'errorMessage';
    container.textContent = 'Your search is blank! Please enter a term to continue';
    input.parentNode.appendChild(container);
}

// Close the error
function closeError() {
    outsideDiv.classList.remove('emptySearchError');
    let errorDiv = document.getElementsByClassName('errorMessage');
    Array.from(errorDiv).forEach(error => error.remove());
}

// Wait until the DOM is fully loaded before executing the script
document.addEventListener('DOMContentLoaded', () => {
    const baseUrl = document.getElementById('app-data').dataset.baseUrl;
    const input = document.getElementById('tagSearch');
    const searchBar = document.querySelector('.search-bar');
    const selectedTagContainer = document.getElementById('selectedTagContainer')
    let currentFocus = -1; // Index of the currently focused suggestion
    let debounceTimer; // Timer for debouncing user input
    let selectedTagList = [];

    // Collapse the search bar when it loses focus (after a short delay)
    searchBar.addEventListener('focusout', (e) => {
        setTimeout(() => {
            const active = document.activeElement;
            const inSearch = searchBar.contains(active);
            const inAutocomplete = active && active.closest('.autocomplete-items');
            if (!inSearch && !inAutocomplete && selectedTagList.length === 0) {
                closeError();
                searchBar.classList.remove('expanded');
                searchBar.classList.remove('drop');
                closeAllLists();
            }
        }, 100);
    });

    // Debounce user input to limit API calls
    input.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(onType, 250);
    });


    // Keyboard navigation for autocomplete suggestions set autocomplete item active when no item currently active
    input.addEventListener('keydown', e => {
        const list = document.getElementById(input.id + 'autocomplete-list');
        const items = list ? Array.from(list.getElementsByTagName('div')) : [];
        if (e.key === 'ArrowDown') {
            currentFocus = (currentFocus + 1) % items.length;
            setActive(items);
        } else if (e.key === 'ArrowUp') {
            currentFocus = (currentFocus - 1 + items.length) % items.length;
            setActive(items);
        } else if (e.key === 'Enter' && currentFocus > -1) {
            e.preventDefault();
            selectedTagList.push(items[currentFocus].value)
            items[currentFocus].click();
        }
    });

    /**
     * Called when the user types into the input.
     * Fetches matching tags from the server and displays suggestions.
     */
    async function onType() {
        const q = input.value.trim();
        // dont search white space
        if (!q) {
            closeAllLists();
            return
        }
        closeError();
        let tags = [];
        // fetch request for tags that match the search string
        try {
            const resp = await fetch(`${baseUrl}tagAutoComplete?tag=${encodeURIComponent(q)}`);
            if (!resp.ok) throw new Error('Network error');
            tags = await resp.json();
        } catch (err) {
            console.error(err);
        }
        closeAllLists();
        if (tags.length === 0 && selectedTagList.length === 0) {
            searchBar.classList.remove('drop');
            return;
        }
        // remove bottom border radius of search ba so autocomplete items fit nicely with the search bar
        searchBar.classList.add('drop');

        // Create a new container for the autocomplete items
        const container = document.createElement('div');
        container.className = 'autocomplete-items';
        selectedTagContainer.appendChild(container);

        // Fill in the suggestions
        tags.forEach(tag => {
            if (!selectedTagList.includes(tag)) {
                const idx = tag.toLowerCase().indexOf(q.toLowerCase());
                let display;
                //highlight matching substring of each tag
                if (idx > -1) {
                    const before = tag.slice(0, idx);
                    const match  = tag.slice(idx, idx + q.length);
                    const after  = tag.slice(idx + q.length);
                    display = `${before}<strong>${match}</strong>${after}`;
                } else {
                    display = tag;
                }
                //create html for each tag
                const item = document.createElement('div');
                item.innerHTML = display + `<input type="hidden" value="${tag}">`;
                item.setAttribute('tabindex', '0'); // Make it focusable with Tab

                // Mouse click selection
                item.addEventListener('click', () => {
                    const tagValue = item.querySelector('input').value;
                    addSelectedTag(tagValue)
                    console.log(selectedTagList)
                    input.value = "";
                    closeAllLists();
                });

                item.addEventListener('keydown', (e) => {
                    const items = Array.from(container.getElementsByTagName('div'));
                    //arrow key navigation
                    if (e.key === 'ArrowDown') {
                        e.preventDefault();
                        const next = (items.indexOf(item) + 1) % items.length;
                        items[next].focus();
                    } else if (e.key === 'ArrowUp') {
                        e.preventDefault();
                        const prev = (items.indexOf(item) - 1 + items.length) % items.length;
                        items[prev].focus();
                        //focus down one item when tab pressed
                    } else if (e.key === 'Tab' && !e.shiftKey) {
                        const next = items.indexOf(item) + 1;
                        if (next < items.length) {
                            e.preventDefault();
                            items[next].focus();
                        } else {
                            closeAllLists(); // move to next focusable element
                        }
                        // focus up when pushing shift + tab
                    } else if (e.key === 'Tab' && e.shiftKey) {
                        const prev = items.indexOf(item) - 1;
                        if (prev >= 0) {
                            e.preventDefault();
                            items[prev].focus();
                        } else {
                            input.focus();
                            e.preventDefault();
                        }
                        // put tag in search bar and close autocomplete when enter pushed
                    } else if (e.key === 'Enter') {
                        e.preventDefault();
                        addSelectedTag(item.textContent)
                        console.log(selectedTagList)
                        input.value = ""
                        closeAllLists();
                        input.focus();
                    }
                });

                // highlights the focussed item when navigating through items with keyboard
                item.addEventListener('focus', () => {
                    const items = Array.from(container.getElementsByTagName('div'));
                    items.forEach(i => i.classList.remove('autocomplete-active'));
                    item.classList.add('autocomplete-active');
                    currentFocus = items.indexOf(item);
                });

                container.appendChild(item);
            }

        });
        currentFocus = -1;
    }

    /**
     * Highlights the currently focused suggestion.
     * @param {HTMLElement[]} items - List of suggestion elements.
     */
    function setActive(items) {
        items.forEach(i => i.classList.remove('autocomplete-active'));
        if (currentFocus > -1 && items[currentFocus]) {
            items[currentFocus].classList.add('autocomplete-active');
            items[currentFocus].focus(); // sync visual focus and DOM focus
        }
    }

    /**
     * Closes all autocomplete suggestion lists in the document.
     */
    function closeAllLists() {
        const lists = document.getElementsByClassName('autocomplete-items');
        Array.from(lists).forEach(list => list.remove());
        if (selectedTagList.length === 0) {
            searchBar.classList.remove('drop');
        }

    }


    // Close suggestion lists when clicking elsewhere in the document
    document.addEventListener('click', e => closeAllLists(e.target));

    function addSelectedTag(tagValue) {
        selectedTagList.push(tagValue)
        selectedTagContainer.classList.add("open")
        const tagBadge = document.createElement('span')
        tagBadge.classList.add("tag-badge")
        tagBadge.textContent = "#" + tagValue
        const deleteButton = document.createElement("button")
        deleteButton.textContent = '\u00D7';
        deleteButton.classList.add("tag-remove")
        deleteButton.value = tagValue
        deleteButton.addEventListener('click', function () {
            deleteTag(deleteButton.value)
        })
        tagBadge.appendChild(deleteButton)
        selectedTagContainer.appendChild(tagBadge)
    }

    function deleteTag(removeTag) {
        const tags = document.querySelectorAll('#selectedTagContainer .tag-badge');
        tags.forEach(tag => {
            const tagText = tag.textContent.trim().substring(1, tag.textContent.length - 1)
            console.log(tagText)
            if (tagText === removeTag) {
                tag.remove()
            }
        })
        selectedTagList = selectedTagList.filter(tag => tag !== removeTag)

        if (selectedTagList.length === 0) {
            selectedTagContainer.classList.remove("open")
            searchBar.classList.remove('expanded');
        }
    }
});
