const searchBar = document.querySelector('.search-bar');

searchBar.addEventListener('focusout', (e) => {
    // Small delay ensures click events (e.g. submit) still register
    setTimeout(() => {
        if (!searchBar.contains(document.activeElement)) {
            searchBar.classList.remove('expanded');
        }
    }, 100);
});