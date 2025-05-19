document.addEventListener('DOMContentLoaded', () => {
    const checkboxes = document.querySelectorAll('.task-filter-checkbox');

    checkboxes.forEach(cb => {
        cb.addEventListener('change', () => {
            // Collect selected states
            const selectedStates = Array.from(checkboxes)
                .filter(cb => cb.checked)
                .map(cb => cb.value);

            // Build query params
            const params = new URLSearchParams();
            selectedStates.forEach(state => params.append('states', state));
            params.append('page', '1'); // Always go back to first page on filter

            // Redirect to new URL
            console.log(`/myRenovations/${id}?${params.toString()}`)
            window.location.href = `/test/myRenovations/${id}?${params.toString()}`;
        });
    });
});