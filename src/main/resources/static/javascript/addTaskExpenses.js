let created_expenses;
let name_field;
let price_field;
let category_field;
let date_field;
const monthAbbreviations = [
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
];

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
    const inner_div = document.createElement("div");
    const title_div = document.createElement("div");
    const info_delete_div = document.createElement("div");
    const info_div = document.createElement("div");
    const name_wrap = document.createElement("div");
    const date_wrap = document.createElement("div");

    const delete_button = document.createElement("button");

    const expense_name = document.createElement("span");
    const price_badge = document.createElement("span");
    const category_badge = document.createElement("span");
    const date_badge = document.createElement("span");

    const day = date.slice(8);
    const month = date.slice(5, 7);
    const year = date.slice(0, 4);

    expense_name.textContent = name;
    price_badge.textContent = "$" + price;
    category_badge.textContent = category;
    date_badge.textContent = monthAbbreviations[month - 1] + " " + day + ", " + year;

    price_badge.className = "badge bg-secondary";
    category_badge.className = "badge bg-secondary";
    date_badge.className = "badge bg-secondary";
    info_div.className = "d-flex align-items-center gap-2 mt-2 mt-sm-0";
    delete_button.className = "button button-red";
    title_div.className = "d-flex justify-content-between align-items-start mb-2";
    name_wrap.className = "text-break";
    date_wrap.className = "ms-2";
    info_delete_div.className = "d-flex justify-content-between align-items-center flex-wrap mb-2";
    expense_preview.className = "renovation-card"
    inner_div.className = "card-body"

    name_wrap.style.flex = "1";

    delete_button.textContent = "Delete";
    delete_button.addEventListener("click", () => {
        delete_button.parentElement.parentElement.parentElement.remove();
    });

    name_wrap.appendChild(expense_name);

    date_wrap.appendChild(date_badge);

    title_div.appendChild(name_wrap);
    title_div.appendChild(date_wrap);

    info_div.appendChild(category_badge);
    info_div.appendChild(price_badge);

    inner_div.appendChild(title_div);
    inner_div.appendChild(info_delete_div);

    info_delete_div.appendChild(info_div);
    info_delete_div.appendChild(delete_button);

    expense_preview.appendChild(inner_div);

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