// document.addEventListener('DOMContentLoaded', () => {
//     let state = "Not Started";
//     const notStarted = [document.getElementById('state-not-started'), document.getElementById('not-started-label'), document.getElementById('not-started-colour')];
//     const inProgress = [document.getElementById('state-in-progress'), document.getElementById('in-progress-label'), document.getElementById('in-progress-colour')];
//     const blocked = [document.getElementById('state-blocked'), document.getElementById('blocked-label'), document.getElementById('blocked-colour')];
//     const completed = [document.getElementById('state-completed'), document.getElementById('completed-label'), document.getElementById('completed-colour')];
//     const cancelled = [document.getElementById('state-cancelled'), document.getElementById('cancelled-label'), document.getElementById('cancelled-colour')];
//
//     //dropdown button
//     const buttonLabel = document.getElementById('button-label');
//     const buttonColour = document.getElementById('button-colour');
//
//     const stateList = [notStarted, inProgress, blocked, completed, cancelled];
//     stateList.forEach((stateCompList) => {
//         const computedStyle = window.getComputedStyle(stateCompList[2]);
//         const colour = computedStyle.backgroundColor;
//         stateCompList[0].addEventListener('click', () => {
//             state = stateCompList[1].textContent;
//             buttonColour.style.backgroundColor = colour;
//             buttonLabel.textContent = state;
//         })
//     })
// });
