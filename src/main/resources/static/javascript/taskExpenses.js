const baseUrl = document.getElementById('app-data').dataset.baseUrl;
//
// addEventListener("DOMContentLoaded", () => {
//     const element = document.getElementById("content")
//     const button = document.getElementById("expensesButton")
//     if (element.children.length === 0) {
//         button.classList.add("disabled-button")
//     } else {
//         button.classList.add("button-primary")
//     }
// })

function deleteExpense(taskId, expenseId, expenseCost) {
    const token = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const header = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(baseUrl + `task/` + taskId + `/expense/` + expenseId + `/delete`, {
        method: 'POST',
        headers: {
            'X-Requested-With': 'XMLHttpRequest',
            [header]: token
        }
    }).then(response => {
        if (response.ok) {
            document.getElementById("expense-" + expenseId).remove();
            const expenseTotalSpan = document.getElementById("expenseTotal")
            const expenseItemsSpan = document.getElementById("expenseItems")
            const expenseTotal = expenseTotalSpan.innerText.slice(1)
            const expenseItems = expenseItemsSpan.innerText
            expenseTotalSpan.innerText = "$" + ((expenseTotal - expenseCost).toFixed(2))
            expenseItemsSpan.innerText = (expenseItems - 1).toString()
            if (expenseItems - 1 === 0) {
                const expensesButton = document.getElementById("expensesButton")
                expensesButton.classList.remove("collapsible")
                expensesButton.classList.add("disabled-button")
                expensesButton.removeEventListener("click", collapsible)
            }
        } else {
            alert("Could not delete expense.")
        }
    })
}