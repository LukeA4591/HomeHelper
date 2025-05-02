const publicRenovationCheck = document.getElementById('publicRenovation')
const confirmationModalElement = document.getElementById('makePublicModal')
confirmationModal = new bootstrap.Modal(confirmationModalElement)

publicRenovationCheck.addEventListener('change', function (event) {
    if (event.target.checked) {
        confirmationModal.show();
    }
})

confirmationModalElement.addEventListener('hidden.bs.modal', function (e) {
    publicRenovationCheck.checked=false;
})