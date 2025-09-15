let memberSuggestionsDiv;
let inputField;
let activeIndex = 0;

document.addEventListener('DOMContentLoaded', () => {
    inputField = document.getElementById("message");
    memberSuggestionsDiv = document.getElementById("member-suggestions");

    memberSuggestionsDiv.addEventListener('mousedown', (e) => {
        e.preventDefault();
    });

    // On input find the last '@' and the string entered after it, if there is a match between string and members
    // display member suggestions div with matching members
    inputField.addEventListener('input', () => {
        const caret = inputField.selectionStart;
        const textBeforeCaret = inputField.value.slice(0, caret);
        const atPos = textBeforeCaret.lastIndexOf("@");

        if (atPos === -1) {
            closeMemberList();
            return;
        }

        const queryRaw = textBeforeCaret.slice(atPos + 1);
        const query = queryRaw.toLowerCase();

        const x = getCaretX(inputField, atPos);
        memberSuggestionsDiv.style.left = (x + 20) + "px";

        if (query.length === 0) {
            showMemberList(members);
            return;
        }

        const filtered = members.filter(m => {
            const full = (m.firstName + ' ' + m.lastName).toLowerCase();
            return full.startsWith(query);
        });

        if (filtered.length === 0) {
            closeMemberList();
            return;
        }

        showMemberList(filtered);
    });

    inputField.addEventListener('blur', closeMemberList);
});

/**
 * Create a members list in html for the mention div
 * @param list the list of members who match the query
 */
function showMemberList(list) {
    memberSuggestionsDiv.style.display = 'block';
    memberSuggestionsDiv.innerHTML = ''; // clear previous items
    window.mentionsList = []

    if (!list || list.length === 0) {
        const empty = document.createElement('div');
        empty.className = 'member-suggestion-empty';
        empty.textContent = 'No matches';
        memberSuggestionsDiv.appendChild(empty);
        return;
    }

    list.forEach((m, i) => {
        const name = m.firstName + ' ' + m.lastName;
        const element = document.createElement('div');
        element.className = 'member-suggestion-item' + (i === activeIndex ? ' active' : '');
        element.dataset.index = i;
        if (m.firstName === 'RenoAI') {
            element.innerHTML = `
              <img src=${baseUrl + "/" + m.image} class="suggestion-pfp">
              <div>
                <div>${name}</div>
              </div>`;
        } else {
            element.innerHTML = `
              <img src=${baseUrl + "/" + m.image} class="suggestion-pfp">
              <div>
                <div>${name}</div>
                <div style="font-size:12px; color:#667;">${m.email}</div>
              </div>`;
        }



        element.addEventListener('mousedown', (e) => {
            onClickMemberElement(e, name, m);
        });

        memberSuggestionsDiv.appendChild(element);
    });


}

function closeMemberList() {
    memberSuggestionsDiv.style.display = 'none';
    memberSuggestionsDiv.innerHTML = '';
}

/**
 * When clicking a given member in the suggestions, autofill the name of the member into the input field
 * and push the mention to the global mentions list
 *
 * @param e       The element of the selected member in the suggestions div
 * @param name    The full name of the selected member
 * @param member  The selected member object
 */
function onClickMemberElement(e, name, member) {
    e.preventDefault();
    const caret = inputField.selectionStart;
    const textBeforeCaret = inputField.value.slice(0, caret);
    const atSignPos = textBeforeCaret.lastIndexOf("@");
    const beforeAtSign = inputField.value.slice(0, atSignPos);
    const afterCaret = inputField.value.slice(caret);

    inputField.value = beforeAtSign + '@' + name + ' ' + afterCaret;

    inputField.setSelectionRange(beforeAtSign.length + name.length + 2, beforeAtSign.length + name.length + 2);

    // window.selectedMemberId = member.id;
    // window.mentionStartPosition = atSignPos;
    // window.selectedMemberName = name;

    window.mentions.push({
        userId: member.id,
        startPosition: atSignPos,
        endPosition: atSignPos + name.length
    });

    closeMemberList();
}

/**
 * ChatGPT helped to create this, calculates the x position of the '@' character using a mirror div
 * so that the suggestions can appear above the '@'.
 * @param input the text input in the text field
 * @param atIndex the index of the @.
 * @returns {number} the x offset to position the suggestion div at.
 */
function getCaretX(input, atIndex) {
    const mirror = document.getElementById("mirror");
    mirror.style.font = window.getComputedStyle(input).font;
    mirror.style.letterSpacing = window.getComputedStyle(input).letterSpacing;
    mirror.textContent = input.value.substring(0, atIndex);
    const span = document.createElement("span");
    span.textContent = "\u200b";
    mirror.appendChild(span);
    const rect = span.getBoundingClientRect();
    const mirrorRect = mirror.getBoundingClientRect();
    mirror.removeChild(span);
    return rect.left - mirrorRect.left;
}
