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
        const caret = inputField.selectionStart;
        const text = inputField.value.slice(0, caret);
        const atPos = text.lastIndexOf("@");

        if (atPos !== -1) {
            const x = getCaretX(inputField, atPos);
            memberSuggestionsDiv.style.left = (x + 20) + "px";
        }
    });

    inputField.addEventListener('focusout', () => {
        closeMemberList();
    });
});


function showMemberList() {
    memberSuggestionsDiv.style.display = 'block';
    members.forEach((m, i) => {
        const element = document.createElement('div');
        element.className = 'member-suggestion-item' + (i === activeIndex ? ' active' : '');
        element.dataset.index = i;
        element.innerHTML = `
        <img src=${baseUrl + "/" + m.image} class="suggestion-pfp">
        <div>
          <div>${m.firstName + ' ' + m.lastName}</div>
          <div style="font-size:12px; color:#667;">${m.email}</div>
        </div>`;
        memberSuggestionsDiv.appendChild(element);
    });
}

function closeMemberList() {
    memberSuggestionsDiv.style.display = 'none';
    memberSuggestionsDiv.innerHTML='';
}

function getCaretX(input, atIndex) {
    const mirror = document.getElementById("mirror");

    // Copy styles that affect width (important for monospace vs proportional fonts)
    mirror.style.font = window.getComputedStyle(input).font;
    mirror.style.letterSpacing = window.getComputedStyle(input).letterSpacing;

    // Put text up to @
    mirror.textContent = input.value.substring(0, atIndex);

    // Add a span at the caret
    const span = document.createElement("span");
    span.textContent = "\u200b"; // zero-width space
    mirror.appendChild(span);

    const rect = span.getBoundingClientRect();
    const mirrorRect = mirror.getBoundingClientRect();

    return rect.left - mirrorRect.left;
}