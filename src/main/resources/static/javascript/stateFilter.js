document.addEventListener('DOMContentLoaded', () => {
    const checkboxes = document.querySelectorAll('.task-filter-checkbox');
    console.log(states)
    checkboxes.forEach(cb => {
        cb.checked = states.includes(cb.value)
        cb.addEventListener('change', () => {
            if (cb.checked) {
                states.push(cb.value);
            } else {
                states.remove(cb.value);
            }
        });
    });
});