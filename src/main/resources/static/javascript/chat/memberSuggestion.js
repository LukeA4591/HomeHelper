let memberSuggestionsDiv;
let inputField;
let activeIndex = 0;

document.addEventListener('DOMContentLoaded', () => {
    inputField = document.getElementById("message");
    memberSuggestionsDiv = document.getElementById("member-suggestions");

    inputField.addEventListener('input', () => {
        let char = inputField.value.charAt(inputField.value.length - 1);
        if (char === '@') {
            showMemberList();
        } else {
            closeMemberList();
        }
    });
});


function showMemberList() {
    members.forEach((m, i) => {
        const element = document.createElement('div');
        element.className = 'member-suggestion-item' + (i === activeIndex ? ' active' : '');
        element.dataset.index = i;
        element.innerHTML = `
        <div>
          <div>${m.fname + m.lname}</div>
          <div style="font-size:12px; color:#667;">@${m.email}</div>
        </div>`;
        memberSuggestionsDiv.appendChild(element);
    });
}

function closeMemberList() {
    memberSuggestionsDiv.innerHTML='';
}