const form = document.getElementById('message-form');
const input = document.getElementById('message');
const container = document.getElementById('message-container');
const csrfToken = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

async function sendMessage(message) {
    await fetch('test/liveChat/send', {
        method: 'POST',
        headers: {
            'Content-Type': 'text/plain',
            [csrfHeader]: csrfToken
            },
        body: message
    });
}

async function fetchMessages() {
    const response = await fetch('test/liveChat/messages');
    const messages = await response.json();
    if (response.ok) {
        console.log(messages)
        container.innerHTML = '';
        messages.forEach(msg => {
            const div = document.createElement('div');
            div.textContent = msg;
            div.className = 'alert alert-secondary';
            container.appendChild(div);
        });
    }
}

form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const message = input.value.trim();
    if (message) {
        await sendMessage(message);
        input.value = '';
    }
});

// Poll every 2 seconds
setInterval(fetchMessages, 10000);
fetchMessages();
