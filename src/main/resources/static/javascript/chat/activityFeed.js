// TODO ideally add this to live activity UI once it exists

document.addEventListener("DOMContentLoaded", () => {
    initializeActivityFeed()
})

function initializeActivityFeed() {
    const activityFeedContainer = document.getElementById('activity-feed-container');

    activityItems.forEach(activityItem => {
        const activityCard = createActivityItem(activityItem);
        activityFeedContainer.appendChild(activityCard);
    });
}

function createActivityItem(activityItem) {
    var template = document.getElementById('activity-feed-item-template');

    var clone = document.importNode(template.content, true);

    clone.querySelector('.activity-icon').innerHTML = getIcon(activityItem);
    console.log('made it to icon')
    clone.querySelector('.activity-sender-name').textContent = activityItem.sender;
    console.log('made it to sender')
    clone.querySelector('.activity-timestamp').textContent = activityItem.timestamp;
    console.log('made it to timestamp')
    clone.querySelector('.activity-message').textContent = getActivityItemMessage(activityItem);
    console.log('made it to message')
    clone.querySelector('.activity-renovation-name').textContent = activityItem.renovationName;

    //TODO add on click which will take user to the idea location, based on activity type.

    return clone
}

function createTaskStateBadge(taskState) {
    switch (taskState) {
        case "Not Started":
            return '<span class="badge bg-secondary">Not Started</span>';
        case "In Progress":
            return '<span class="badge bg-primary">In Progress</span>';
        case "Blocked":
            return '<span class="badge bg-warning">Blocked</span>';
        case "Completed":
            return '<span class="badge bg-success">Completed</span>';
        case "Cancelled":
            return '<span class="badge bg-danger">Cancelled</span>';
        default:
            return '';
    }
}

function getActivityItemMessage(activityItem) {
    switch(activityItem.type) {
        case "taskCreated":
            return `created a task '${activityItem.taskName}' for `
        case "taskStateChanged":
            return `changed task ${activityItem.taskName} from ${createTaskStateBadge(activityItem.prevTaskState)}
            to ${createTaskStateBadge(activityItem.newTaskState)} for `
        case "taskEdited":
            return `edited task '${activityItem.taskName}' for `
        case "budgetEdited":
            return `edited budget for `
        case "expenseAdded":
            return `added a <span class="expense-highlight">${activityItem.expenseAmount}</span> expense for 
            '${activityItem.expenseName}' to `
        case "inviteAccepted":
            return `accepted your invitation to `
        case "inviteDeclined":
            return `declined your invitation to `
    }
}

const svgIcons = {
    taskCreated: `<div class="text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-file-plus2-icon lucide-file-plus-2">
    <path d="M4 22h14a2 2 0 0 0 2-2V7l-5-5H6a2 2 0 0 0-2 2v4" />
    <path d="M14 2v4a2 2 0 0 0 2 2h4" />
    <path d="M3 15h6" />
    <path d="M6 12v6" />
  </svg>
</div>`,
    taskStateChanged: `<div class="text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-move-horizontal-icon lucide-move-horizontal">
    <path d="m18 8 4 4-4 4" />
    <path d="M2 12h20" />
    <path d="m6 8-4 4 4 4" />
  </svg>
</div>
`,
    taskEdited: `<div class="text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-square-pen-icon lucide-square-pen">
    <path d="M12 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
    <path d="M18.375 2.625a1 1 0 0 1 3 3l-9.013 9.014a2 2 0 0 1-.853.505l-2.873.84a.5.5 0 0 1-.62-.62l.84-2.873a2 2 0 0 1 .506-.852z" />
  </svg>
</div>`,
    budgetEdited: `<div class="text-primary">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" className="lucide lucide-dollar-sign-icon lucide-dollar-sign">
    <line x1="12" x2="12" y1="2" y2="22" />
    <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
  </svg>
</div>`,
    expenseAdded: `<div class="text-primary">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-circle-dollar-sign-icon lucide-circle-dollar-sign">
    <circle cx="12" cy="12" r="10" />
    <path d="M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8" />
    <path d="M12 18V6" />
  </svg>
</div>`,
    inviteAccepted: `<div class="text-success">
  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-mail-check-icon lucide-mail-check">
    <path d="M22 13V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v12c0 1.1.9 2 2 2h8" />
    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
    <path d="m16 19 2 2 4-4" />
  </svg>
</div>`,
    inviteDeclined:
        `<div class="text-danger">
  <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-mail-x-icon lucide-mail-x">
    <path d="M22 13V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v12c0 1.1.9 2 2 2h9" />
    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
    <path d="m17 17 4 4" />
    <path d="m21 17-4 4" />
  </svg>
</div>`,
};


function getIcon(activityItem) {
    return svgIcons[activityItem.type] || svgIcons.default;
}