/** Activates the currently selected task icon **/

// From this point to the next comment ChatGPT helped to code this
document.addEventListener("DOMContentLoaded", function () {
    document.addEventListener("click", function (event) {
        const addImageBtn = event.target.closest(".add-image-button");

        if (addImageBtn) {
            const savedIcon = addImageBtn.getAttribute("data-icon");
            const taskId = addImageBtn.getAttribute("data-task-id");

            document.getElementById('taskId').value = taskId;
            document.getElementById('selectedIcon').value = savedIcon;

            document.querySelectorAll(".task-icon-button").forEach(btn => {
                btn.classList.remove("active");
            });

            if (savedIcon) {
                const activeButton = document.querySelector(`.task-icon-button[data-icon="${savedIcon}"]`);
                if (activeButton) {
                    activeButton.classList.add("active");
                }
            }
        }
    });
// To here
    const taskIconButtons = document.querySelectorAll(".task-icon-button");

    taskIconButtons.forEach((btn) => {
        btn.addEventListener("click", (e) => {
            taskIconButtons.forEach(f => f.classList.remove('active'));
            e.target.classList.add("active");
            document.getElementById('selectedIcon').value = e.target.getAttribute('data-icon');
        });
    });
});