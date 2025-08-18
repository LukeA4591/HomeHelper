// Add a fade out animation from the toast on loading the members tab
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(function () {
        document.getElementById("invitationsSentToast").classList.add('fade-out');
    }, 3000);
});

// Remove show from the toast on loading the members tab
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(function () {
        document.getElementById("invitationsSentToast").classList.remove('show');
    }, 4000);
});