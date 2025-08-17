import {formatChatFullDate} from "./chatUtils.js";

/**
 * Handles chat-related UI interactions, including message form submission and message display.
 */
export class UI {

    /**
     * Initializes the message form UI and sets up the submit event listener. Also sets up an input listener for
     * character counting
     *
     * @param {function(string): void} onSendMessageCallback - A callback to invoke when a message is submitted.
     */
    initMessagesUI(onSendMessageCallback, onLoadMessageHistoryCallback) {
        this.messageForm = this.#getElement("message-form");
        this.messagesContainer = this.#getElement("message-container");

        if (this.messageForm) {
            const inputField = this.messageForm.querySelector('input[name="message-input"]');
            const charCounterLabel = this.messageForm.querySelector(".char-counter-label");
            const errorMessage = this.messageForm.querySelector("#message-error");
            const sendButton = this.messageForm.querySelector("button[type='submit'], .button-primary");
            const maxLength = 2048;
            const overMaxLengthErrorMessage = "Message must be 2048 characters or less"

            // Disables the send button on page load (input length is zero on load)
            if (sendButton) {
                sendButton.disabled = true;
                sendButton.style.backgroundColor = "var(--color-gray-disabled)";
                sendButton.style.cursor = "default";
            }

            this.messageForm.addEventListener("submit", (event) => {
                event.preventDefault();

                const formData = new FormData(event.target);
                const message = formData.get("message-input").trim();
                if (!message || message === "") {
                    return;
                }

                onSendMessageCallback(message);
                event.target.reset();

                setCharacterCounterLabel(charCounterLabel, 0, 2048);
            });

            inputField.addEventListener("input", () => {
                const currentLength = inputField.value.length;
                const isTooLong = currentLength > maxLength;
                const isEmpty = currentLength <= 0;

                const disableSendButton = () => {
                    if (sendButton) {
                        sendButton.style.backgroundColor = "var(--color-gray-disabled)";
                        sendButton.disabled = true;
                        sendButton.style.cursor = "default";
                    }
                };

                const enableSendButton = () => {
                    if (sendButton) {
                        sendButton.style.backgroundColor = "var(--color-primary)";
                        sendButton.disabled = false;
                        sendButton.style.cursor = "pointer";
                    }
                };

                const showError = (msg) => {
                    if (errorMessage) {
                        errorMessage.textContent = msg;
                        errorMessage.style.display = "block";
                    }
                };

                const hideError = () => {
                    if (errorMessage) {
                        errorMessage.style.display = "none";
                    }
                };

                if (isTooLong) {
                    showError(overMaxLengthErrorMessage);
                    disableSendButton();
                } else if (isEmpty) {
                    hideError();
                    disableSendButton();
                } else {
                    hideError();
                    enableSendButton();
                }
            });
        }

        if (this.messagesContainer) {
            this.messagesContainer.addEventListener('scroll', (event) => {
                const scrollTop = event.target.scrollTop;
                if (scrollTop <= 700) {
                    onLoadMessageHistoryCallback();
                }
            })
        }
    }

    addMessagesToTop(messages) {
        const elements = messages.map((message) => this.#createMessageElement(message));
        this.messagesContainer.prepend(...elements)
    }

    /**
     * Appends a new message to the messages container in the DOM.
     *
     * @param {Object} message - The message object to display.
     */
    addMessage(message) {
        const element = this.#createMessageElement(message);
        if (!element) {
            return;
        }
        this.messagesContainer.append(element)


        const atBottom = (this.messagesContainer.clientHeight + this.messagesContainer.scrollTop) >= this.messagesContainer.scrollHeight
        this.messagesContainer.appendChild(element)
        if (atBottom || message.user.id === userId) {
            this.messagesContainer.scrollTop = this.messagesContainer.scrollHeight
        }
    }

    #createMessageElement(message) {
        if (!this.messagesContainer) {
            return;
        }

        const template = document.getElementById("message-template")
        if(!template) {
            console.error('Message Template not found')
            return
        }

        const clone = template.content.cloneNode(true)
        const contentElement = clone.querySelector(".message-content")
        const nameElement = clone.querySelector(".user-name")
        const imageElement = clone.querySelector(".user-img")
        const dateElement = clone.querySelector(".date");

        if (contentElement) contentElement.textContent = message.content
        if (nameElement) nameElement.textContent = message.user.firstName + " " + message.user.lastName
        if (imageElement) imageElement.src = baseUrl + "/" + message.user.image
        if (dateElement) dateElement.innerText = message.formattedDate;

        return clone;
    }

    #createDateSeparator(date) {
        if (!this.messagesContainer) {
            return;
        }

        const template = this.#getElement("date-separator-template");
        if (!template) {
            return;
        }

        const clone = template.content.cloneNode(true);
        const dateElement = clone.querySelector(".date");
        if (dateElement) {
            dateElement.innerText = formatChatFullDate(date);
        }

    }

    /**
     * Inserts a date separator element into the messages' container.
    *
    * @param {Date} date - The date to display in the separator.
    */
    addDateSeparator(date) {
        const element = this.#createDateSeparator(date);
        if (element) {
            this.messagesContainer.appendChild(clone)
        }       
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