/**
 * Handles chat-related UI interactions, including message form submission and message display.
 */
export class UI {

    /**
     * Initializes the message form UI and sets up the submit event listener.
     *
     * @param {function(string): void} onSendMessageCallback - A callback to invoke when a message is submitted.
     */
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

                const charCounterLabel = this.messageForm.querySelector(".char-counter-label");
                setCharacterCounterLabel(charCounterLabel, 0, 2048);
            });
        }
    }

    /**
     * Appends a new message to the messages container in the DOM.
     *
     * @param {Object} message - The message object to display.
     */
    addMessage(message) {
        if (!this.messagesContainer) {
            return;
        }

        const template = document.getElementById("message-template")
        if(!template) {
            console.error('Message Template not found')
            return null
        }

        const clone = template.content.cloneNode(true)
        const contentElement = clone.querySelector(".message-content")

        if (contentElement) contentElement.textContent = message.content

        this.messagesContainer.appendChild(clone)
        //const element = document.createElement('div');
        //element.innerText = message.content;
        //this.messagesContainer.appendChild(element);
    }

    /**
     * Safely retrieves a DOM element by ID.
     *
     * @private
     * @param {string} id - The ID of the element to retrieve.
     * @returns {HTMLElement|null} The found element, or null if not found.
     */
    #getElement(id) {
        const element = document.getElementById(id);
        if (!element) {
            console.error(`Element with ID ${id} not found`);
        }
        return element;
    }
}