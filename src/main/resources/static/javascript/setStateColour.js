document.addEventListener('DOMContentLoaded', () => {
    const select = document.getElementById('stateSelect');
    const mapClass = {
        NOT_STARTED:  'state-not-started',
        IN_PROGRESS:  'state-in-progress',
        BLOCKED:      'state-blocked',
        COMPLETED:    'state-completed',
        CANCELLED:    'state-cancelled'
    };

    function refreshStateColor() {
        // remove any of our state-classes
        Object.values(mapClass).forEach(c => select.classList.remove(c));
        // add the one for the current value
        const c = mapClass[ select.value ];
        if (c) select.classList.add(c);
    }

    // on change…
    select.addEventListener('change', refreshStateColor);
    // …and once at startup to catch the default
    refreshStateColor();
});

