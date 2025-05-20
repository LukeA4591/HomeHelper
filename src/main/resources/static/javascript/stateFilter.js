console.log(states)
document.addEventListener('DOMContentLoaded', () => {

    const checkboxes = document.querySelectorAll('.task-filter-checkbox');
    checkboxes.forEach(cb => {
        cb.checked = states.includes(cb.value)
        cb.addEventListener('change', () => {

        });
    });
});