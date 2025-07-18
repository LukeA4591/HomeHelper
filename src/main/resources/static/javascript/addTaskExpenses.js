let created_expenses;
let name_field;
let price_field;
let category_field;
let date_field;

document.addEventListener("DOMContentLoaded", () => {
    created_expenses = document.getElementById("created-expenses");
    name_field = document.getElementById("expenseName");
    price_field = document.getElementById("expensePrice");
    category_field = document.getElementById("expenseCategoryDropdown");
    date_field = document.getElementById("dateInput");
    resetFields();
})

function selectCategory(element) {
    const selectedText = element.textContent;
    const selectedValue = element.getAttribute("data-value");

    document.getElementById("expenseCategoryDropdown").textContent = selectedText;
    document.getElementById("stateInput").value = selectedValue;
}

function resetFields() {
    name_field.value = "";
    price_field.value = "";
    category_field.textContent = "Miscellaneous"
    date_field.value = new Date().toISOString().slice(0, 10);
}

function createPreview(name, price, category, date) {
    const expense_preview =  document.createElement("div");
    const delete_button = document.createElement("button");

    expense_preview.className = "renovation-card"
    expense_preview.textContent = name + " " + price + " " + category + " " + date;

    delete_button.className = "button button-red";
    delete_button.textContent = "Delete";
    expense_preview.appendChild(delete_button);
    delete_button.addEventListener("click", () => {
        delete_button.parentElement.remove();
    });

    created_expenses.appendChild(expense_preview);
}

function onAddClicked() {
    let name = name_field.value;
    let price = price_field.value;
    let category = category_field.textContent;
    let date = date_field.value;
    createPreview(name, price, category, date);
    resetFields();
}