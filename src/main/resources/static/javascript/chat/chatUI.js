export class UI {
    /* Messages */
    initMessagesUI(onSendMessageCallback) {
        this.messageForm = this.#getElement("message-form");
        this.messagesContainer = this.#getElement("message-container");

        if (this.messageForm) {
            this.messageForm.addEventListener("submit", (event) => {
                event.preventDefault();

                const formData = new FormData(event.target);
                const message = formData.get("message-input").trim();
                if (!message || message === "") {
                    return;
                }

                onSendMessageCallback(message);
                event.target.reset();
            });
        }
    }

    addMessage(message) {
     if (!this.messagesContainer) {
         return;
     }
     const element = document.createElement('div');
     element.innerText = message.content;
     this.messagesContainer.appendChild(element);
    }

    #getElement(id) {
        const element = document.getElementById(id);
        if (!element) {
            console.error(`Element with ID ${id} not found`);
        }
        return element;
    }
}