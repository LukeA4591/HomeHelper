export class UI {
    initMessagesUI(onSendCallback) {
        this.messageForm = this.#getElement('chat-form');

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

    #getElement(id) {
        const element = document.getElementById(id);
        if (!element) {
            console.error(`Error with ID ${id} not found`);
        }
        return element;
    }
}