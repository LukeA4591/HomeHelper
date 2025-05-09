document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('tagSearch');
    const searchBar = document.querySelector('.search-bar');
    let currentFocus = -1;
    let debounceTimer;

    searchBar.addEventListener('focusout', (e) => {
        setTimeout(() => {
            if (!searchBar.contains(document.activeElement)) {
                searchBar.classList.remove('expanded');
            }
        }, 100);
    });


    input.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(onType, 250);
    });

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
            items[currentFocus].click();
        }
    });

    async function onType() {
        const q = input.value.trim();
        if (!q) {
            closeAllLists();
            return
        }

        let tags = [];
        try {
            //TODO URL wont work in prod
            const resp = await fetch(`/test/tagAutoComplete?tag=${encodeURIComponent(q)}`);
            if (!resp.ok) throw new Error('Network error');
            tags = await resp.json();
        } catch (err) {
            console.error(err);
        }
        closeAllLists();
        if (tags.length === 0) {
            searchBar.classList.remove('drop');
            return;
        }
        searchBar.classList.add('drop');

        const container = document.createElement('div');
        container.id = input.id + 'autocomplete-list';
        container.className = 'autocomplete-items';
        input.parentNode.appendChild(container);

        tags.forEach(tag => {
            const item = document.createElement('div');
            // highlight matching prefix
            const prefix = tag.substr(0, q.length);
            item.innerHTML = `<strong>${prefix}</strong>${tag.substr(q.length)}`;
            // hidden value
            item.innerHTML += `<input type="hidden" value="${tag}">`;
            // click to select
            item.addEventListener('click', () => {
                input.value = item.getElementsByTagName('input')[0].value;
                closeAllLists();
            });
            container.appendChild(item);
        });
        currentFocus = -1;
    }

    function setActive(items) {
        items.forEach(i => i.classList.remove('autocomplete-active'));
        if (items[currentFocus]) {
            items[currentFocus].classList.add('autocomplete-active');
            items[currentFocus].scrollIntoView({block: 'nearest'});
        }
    }

    function closeAllLists(elmnt) {
        searchBar.classList.remove('drop');
        const lists = document.getElementsByClassName('autocomplete-items');
        Array.from(lists).forEach(list => {
            if (elmnt !== list && elmnt !== input) {
                list.parentNode.removeChild(list);
            }
        });
    }

    document.addEventListener('click', e => closeAllLists(e.target));
});
