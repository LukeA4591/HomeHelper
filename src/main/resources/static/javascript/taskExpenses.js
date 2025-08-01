const baseUrl = document.getElementById('app-data').dataset.baseUrl;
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
        } else {
            alert("Could not delete expense.")
        }
    })
}

//.innerText = "$" + ((expenseTotal - expenseCost).toFixed(2))
    //.innerText = (expenseItems - 1).toString()