/** Activates the currently selected task icon **/

const taskIconButtons = document.querySelectorAll(".task-icon-button");

taskIconButtons.forEach((btn) => {
    btn.addEventListener("click", (e) => {
        taskIconButtons.forEach(f => f.classList.remove('active'));
        e.target.classList.add("active");
    });
});