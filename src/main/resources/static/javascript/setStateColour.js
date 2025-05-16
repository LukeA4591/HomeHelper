document.addEventListener('DOMContentLoaded', () => {
    let state = "Not Started";
    //state Divs
    const notStartedDiv = document.getElementById('state-not-started');
    const inProgressDiv = document.getElementById('state-in-progress');
    const blockedDiv = document.getElementById('state-blocked');
    const completedDiv = document.getElementById('state-completed');
    const cancelledDiv = document.getElementById('state-cancelled');

    //dropdown button
    const dropdownButton = document.getElementById('stateDropdown');

    //set button to not started colour
    dropdownButton.style.backgroundColor = window.getComputedStyle(notStartedDiv).backgroundColor;

    const divList = [notStartedDiv, inProgressDiv, blockedDiv, completedDiv, cancelledDiv];
    divList.forEach((div) => {
        const computedStyle = window.getComputedStyle(div);
        const colour = computedStyle.backgroundColor;
        div.addEventListener('click', () => {
            state = div.textContent;
            dropdownButton.textContent = div.textContent;
            dropdownButton.style.backgroundColor = colour;
        })
    })
});
