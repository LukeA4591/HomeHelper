document.addEventListener('DOMContentLoaded', () => {
    const form  = document.querySelector('form.search-bar');
    const input = form.querySelector('.search-input');
    const btn   = form.querySelector('button.search-submit');

    // intercept button clicks
    btn.addEventListener('click', e => {
        // if it isn't expanded yet, prevent the submit and expand
        if (!form.classList.contains('expanded')) {
            e.preventDefault();
            form.classList.add('expanded');
            input.focus();
        }
        // otherwise let it go through and submit
    });

    document.getElementById("submit-btn").addEventListener("click", function (event) {
        event.preventDefault();
    });
});