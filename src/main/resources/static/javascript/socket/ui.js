export class UI {
    initMessagesUI(onSendCallback) {
        this.messageForm = this.#getElement('chat-form');
        this.messageContainer = this.#getElement('message-container');

        console.log("running")

        if (this.messageForm) {
            this.messageForm.addEventListener("submit", (event) => {
                event.preventDefault(); // prevent submission

                const formData = new FormData(event.target);
                const message = formData.get("message");
                if (!message || message.trim() === "") {
                    return;
                }

                onSendCallback(message);
                event.target.reset();
            })
        }
    }

    addMessage(message) {
        if (!this.messageContainer) {
            return;
        }

        const element = document.createElement("div");
        element.innerText = message;
        this.messageContainer.appendChild(element);
    }

    #getElement(id) {
        const element = document.getElementById(id);
        if (!element) {
            console.error(`Error with ID ${id} not found`);
        }
        return element;
    }
}