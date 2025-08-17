import {formatChatShortDateTime, formatChatTime, isToday} from "./chatUtils.js";

/**
 * Handles the coordination between the chat UI and the WebSocket socket manager.
 */
export class MessageManager {
    /**
     * @param {UI} ui - The UI instance used to display messages and register events.
     * @param {SocketManager} socketManager - The WebSocket manager used to send and receive messages.
     */
    constructor(ui, socketManager) {
        this.ui = ui;
        this.socketManager = socketManager;
        this.lastMessage = null;
        this.topMessage = null;
        this.isLoadingPreviousMessages = false;
        this.loadedAllMessages = false;
    }

    /**
     * Initializes the message manager by setting up UI listeners and WebSocket message handlers.
     */
    init() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this), this.#loadPreviousMessages.bind(this));
        this.socketManager.onMessage(this.#handleIncomingRawMessage.bind(this));
        this.socketManager.onChannelConnect(this.#loadMessageHistory.bind(this));
    }

    /**
     * Handles messages sent from the UI and forwards them through the socket.
     * @param {string} message - The message content to send.
     * @private
     */
    async #handleOutgoingMessage(message) {
        try {
            await this.socketManager.sendMessage(message);
        } catch (error) {
            console.error("Failed to send message:", error);
        }
    }

    #parseMessage(message) {
        // parse the date from ISO timestamp
        const parsedDate = new Date(message.date);
        const formattedDate = isToday(parsedDate) ?
            formatChatTime(parsedDate) :
            formatChatShortDateTime(parsedDate)

        return message = {
            ...message,
            date: parsedDate,
            formattedDate: formattedDate
        };
    }

    #handleIncomingRawMessage(message) {
        message = this.#parseMessage(message);
        this.#handleIncomingMessage(message);
    }

    /**
     * Handles messages received from the WebSocket and forwards them to the UI.
     * @param message - The incoming message object.
     * @private
     */
    #handleIncomingMessage(message) {
        if (!this.lastMessage || this.#isDateChangedSinceLastMessage(message.date)) {
            this.ui.addDateSeparator(message.date);
        }
        this.lastMessage = message;
        this.ui.addMessage(message);
    }

    #handleIncomingPreviousMessages(messages) {
        this.ui.addMessagesToTop(messages)
        this.lastMessage = messages[0]
    }

    #renderMessage(message) {
        this.ui.addMessage(message);
    }

    /**
     * Determines whether the given message's date differs from the date of the last message.
     *
     * @param {Date} date - The date of the incoming message to compare against the last message's date.
     * @returns {boolean} True if the incoming message's date is different from the last message's date; otherwise, false.
     */
    #isDateChangedSinceLastMessage(date) {
        const a = date;
        const b = this.lastMessage.date;

        return (
            a.getFullYear() !== b.getFullYear() ||
            a.getMonth() !== b.getMonth() ||
            a.getDate() !== b.getDate()
        );
    }


    /**
     * Loads the full message history for the current chat channel.
     *
     * @returns {Promise<void>} Resolves when all messages have been fetched and processed
     * @throws {Error} If the request fails or the response cannot be parsed as JSON
     */
    async #loadMessageHistory(){

        try{
            const response = await fetch(baseUrl + '/chat/' + channelId + '/history')
            let messages = await response.json();
            messages = messages.map((message) => this.#parseMessage(message))
            messages.reverse();
            messages.forEach(message => {
                this.#handleIncomingMessage(message);
            });
            
            if (messages.length > 0) {
                this.firstMessage = messages[0];
            }
        } catch (error) {
            console.error(error);
        }
    }

    async #loadPreviousMessages() {
        if (!this.firstMessage) {
            // there are no messages in the channel
            this.loadedAllMessages = true;
        }
        if (this.isLoadingPreviousMessages || this.loadedAllMessages) {
            return;
        }

        this.isLoadingPreviousMessages = true;


        try {
            const params = new URLSearchParams();
            params.append('lastMessageId', this.firstMessage.id);
            params.append('lastMessageTimestamp', this.firstMessage.date.toISOString());
            
            const url = baseUrl + '/chat/' + channelId + "/previous" + "?" + params.toString();
            const response = await fetch(url)
            let messages = await response.json();
            messages = messages.map((message) => this.#parseMessage(message))
            messages.reverse();
            this.#handleIncomingPreviousMessages(messages);

            if (messages.length > 0) {
                this.firstMessage = messages[0];
            } else {
                this.loadedAllMessages = true;
            }
        } catch (error) {
            console.error(error);
        } finally {
            this.isLoadingPreviousMessages = false;
        }
    }
}