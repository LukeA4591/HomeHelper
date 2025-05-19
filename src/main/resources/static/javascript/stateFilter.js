const params = new URLSearchParams(window.location.search);
let states = params.getAll('states');
console.log(states)
document.addEventListener('DOMContentLoaded', () => {
    const checkboxes = document.querySelectorAll('.task-filter-checkbox');
    checkboxes.forEach(cb => {
        cb.checked = states.contains(cb.value)
        cb.addEventListener('change', () => {
            if (cb.checked) {
                states.push(cb.value);
            } else {
                states.remove(cb.value);
            }
        });
    });
});