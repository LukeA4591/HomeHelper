// ChatGPT
const baseUrl = document.getElementById('app-data').dataset.baseUrl;
function deleteExpense(taskId, expenseId) {
    const token = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const header = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    console.log("Task " + taskId )
    console.log(expenseId)

    fetch(baseUrl + `task/` + taskId + `/expense/` + expenseId + `/delete`, {
        method: 'POST',
        headers: {
            'X-Requested-With': 'XMLHttpRequest',
            [header]: token
        }
    }).then(response => {
        if (response.ok) {
            console.log("hi")
        } else {
            console.log("oh no")
        }
    })
}