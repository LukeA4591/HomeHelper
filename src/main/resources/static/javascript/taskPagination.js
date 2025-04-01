let tasksContainer;

document.addEventListener("DOMContentLoaded", function() {
    tasksContainer = document.getElementById("tasks-container")
    requestTasks();
});

const submitPageForm = () => {
    const pageInput = document.getElementById("pageInput");
    const value = pageInput.value
    const screenHeight = window.innerHeight
    const itemsToShow = Math.max(1, Math.floor((screenHeight - 400) / 150))
    fetch(`/myRenovations/${id}/tasks?page=${page}&size=${itemsToShow}&gotoPage=${value}`)
        .then(response => response.text())
        .then(html => tasksContainer.innerHTML = html)
        .then(() => {
            document.getElementById("pageForm").addEventListener("submit",  (event) => {
                event.preventDefault();
                submitPageForm();
            })
        })
        .catch(error => {
            console.error("Error fetching tasks:", error);
        });

    return true;
}

const requestTasks = () => {
    const screenHeight = window.innerHeight
    const itemsToShow = Math.max(1, Math.floor((screenHeight - 400) / 150))
    fetch(`/myRenovations/${id}/tasks?page=${page}&size=${itemsToShow}`)
        .then(response => response.text())
        .then(html => tasksContainer.innerHTML = html)
        .then(() => {
            document.getElementById("pageForm").addEventListener("submit",  (event) => {
                event.preventDefault();
                submitPageForm();
            })
        })
        .catch(error => {
            console.error("Error fetching tasks:", error);
        })
}