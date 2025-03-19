/** Ensures the correct icon is highlighted to show as active/selected **/
const header = document.getElementById("taskIconDiv");
const taskButtons = header.getElementsByClassName("task-icon-button");
for (let i = 0; i < taskButtons.length; i++) {
    taskButtons[i].addEventListener("click", function () {
        const current = document.getElementsByClassName("active");
        current[0].className = current[0].className.replace("-active", "");
        this.className += "-active";
    });
}