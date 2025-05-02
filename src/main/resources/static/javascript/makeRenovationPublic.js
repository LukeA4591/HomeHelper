const publicRenovationCheck = document.getElementById('publicRenovation')

publicRenovationCheck.addEventListener('change', function (event) {
    if (event.target.checked) {
        const confirmationModal = new bootstrap.Modal(document.getElementById('makePublicModal'));
        confirmationModal.show();
    }
})