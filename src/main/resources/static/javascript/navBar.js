const searchBar2 = document.querySelector('.search-bar');

searchBar2.addEventListener('focusout', (e) => {
    // Small delay ensures click events (e.g. submit) still register
    setTimeout(() => {
        if (!searchBar2.contains(document.activeElement)) {
            searchBar2.classList.remove('expanded');
        }
    }, 100);
});