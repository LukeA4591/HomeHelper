document.addEventListener('DOMContentLoaded', () => {
    console.log('here 3')
    const checkboxes = document.querySelectorAll('.task-filter-checkbox');

    checkboxes.forEach(cb => {
        console.log('here 2')
        cb.addEventListener('change', () => {
            console.log('here')
            // Collect selected states
            const selectedStates = Array.from(checkboxes)
                .filter(cb => cb.checked)
                .map(cb => cb.value);

            // Build query params
            const params = new URLSearchParams();
            selectedStates.forEach(state => params.append('states', state));
            params.append('page', '1'); // Always go back to first page on filter

            // Redirect to new URL
            window.location.href = `/myRenovations/${id}?${params.toString()}`;
        });
    });
});