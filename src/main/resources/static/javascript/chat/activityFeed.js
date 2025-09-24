// TODO ideally add this to live activity UI once it exists

import {formatRelativeTime} from "./chatUtils.js";

/**
 * Initialise the activity feed content when the dashboard is loaded
 */
document.addEventListener("DOMContentLoaded", () => {
    initializeActivityFeed()
})

/**
 * Initialising activity feed passing notifications from time leaf to create each activity item
 */
function initializeActivityFeed() {
    const activityFeedContainer = document.getElementById('activity-feed-items-container');

    activityItems.forEach(activityItem => {
        const activityCard = createActivityItem(activityItem);
        activityFeedContainer.appendChild(activityCard);
    });
}

/**
 * Creates an activity feed item using information from the activityItem object by
 * using the activityFeedItemTemplate
 * @param activityItem activity item object passed from java
 * @returns {Node | ActiveX.IXMLDOMNode} returns the html object
 */
function createActivityItem(activityItem) {
    const template = document.getElementById('activity-feed-item-template');
    const clone = template.content.cloneNode(true);
    clone.querySelector('.activity-icon').innerHTML = getIcon(activityItem);
    clone.querySelector('.activity-sender-name').textContent = activityItem.sender;
    clone.querySelector('.activity-timestamp').textContent = formatRelativeTime(activityItem.timestamp);
    clone.querySelector('.activity-message').innerHTML = getActivityItemMessage(activityItem);

    // Add links to appropriate destination based on activity type
    const link = clone.querySelector('a.activity-link');
    switch (activityItem.type) {
        case "taskCreated":
        case "taskEdited":
        case "taskStateChanged":
        case "expenseAdded":
            link.href = `${BASE_URL}renovation/${activityItem.renovationId}/tasks/${activityItem.taskId}`;
            break;
        case "budgetEdited":
            link.href = `${BASE_URL}renovation/${activityItem.renovationId}/budget`;
            break;
        case "inviteAccepted":
        case "inviteDeclined":
            link.href = `${BASE_URL}renovation/${activityItem.renovationId}/members`;
            break;
        default:
            link.href = `${BASE_URL}renovation/${activityItem.renovationId}`;
    }

    return clone
}

/**
 * Create task state badge to be used in activity item message
 * @param taskState the task state
 * @returns {string} string containing the html for the task state badge
 */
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

// Refactored by ChatGPT
function getActivityItemMessage(activityItem) {
    const messages = {
        taskCreated: (item) => `created a task '${item.taskName}' for `,
        taskStateChanged: (item) => `changed task state '${item.taskName}' from ${createTaskStateBadge(item.prevTaskState)} → ${createTaskStateBadge(item.newTaskState)} for `,
        taskEdited: (item) => `edited task '${item.taskName}' for `,
        budgetEdited: () => `edited budget for `,
        expenseAdded: (item) => `added a <span class="expense-highlight">${item.expenseAmount}</span> expense for '${item.expenseName}' to `,
        inviteAccepted: () => `accepted your invitation to `,
        inviteDeclined: () => `declined your invitation to `,
    };
    const renovationName = `<b><i>${activityItem.renovationName}</i></b>`

    // Use the function if exists, else fallback to empty string
    return messages[activityItem.type] ?
        messages[activityItem.type](activityItem) + renovationName :
        '';
}

/**
 * Icons for activity items based on the type of activity item
 */
const svgIcons = {
    taskCreated: `<div class="stat-icon text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-file-plus2-icon lucide-file-plus-2">
    <path d="M4 22h14a2 2 0 0 0 2-2V7l-5-5H6a2 2 0 0 0-2 2v4" />
    <path d="M14 2v4a2 2 0 0 0 2 2h4" />
    <path d="M3 15h6" />
    <path d="M6 12v6" />
  </svg>
</div>`,
    taskStateChanged: `<div class="stat-icon text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-move-horizontal-icon lucide-move-horizontal">
    <path d="m18 8 4 4-4 4" />
    <path d="M2 12h20" />
    <path d="m6 8-4 4 4 4" />
  </svg>
</div>
`,
    taskEdited: `<div class="stat-icon text-warning">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-square-pen-icon lucide-square-pen">
    <path d="M12 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
    <path d="M18.375 2.625a1 1 0 0 1 3 3l-9.013 9.014a2 2 0 0 1-.853.505l-2.873.84a.5.5 0 0 1-.62-.62l.84-2.873a2 2 0 0 1 .506-.852z" />
  </svg>
</div>`,
    budgetEdited: `<div class="stat-icon color-primary">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" className="lucide lucide-dollar-sign-icon lucide-dollar-sign">
    <line x1="12" x2="12" y1="2" y2="22" />
    <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
  </svg>
</div>`,
    expenseAdded: `<div class="stat-icon color-primary">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-circle-dollar-sign-icon lucide-circle-dollar-sign">
    <circle cx="12" cy="12" r="10" />
    <path d="M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8" />
    <path d="M12 18V6" />
  </svg>
</div>`,
    inviteAccepted: `<div class="stat-icon text-success">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-mail-check-icon lucide-mail-check">
    <path d="M22 13V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v12c0 1.1.9 2 2 2h8" />
    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
    <path d="m16 19 2 2 4-4" />
  </svg>
</div>`,
    inviteDeclined:
        `<div class="stat-icon text-danger">
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-mail-x-icon lucide-mail-x">
    <path d="M22 13V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v12c0 1.1.9 2 2 2h9" />
    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
    <path d="m17 17 4 4" />
    <path d="m21 17-4 4" />
  </svg>
</div>`,
};

/**
 * Gets the icon given the activity item type
 * @param activityItem the activity item
 * @returns {*} returns the svg html for icon
 */
function getIcon(activityItem) {
    return svgIcons[activityItem.type] || svgIcons.default;
}