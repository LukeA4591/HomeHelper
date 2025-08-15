import {formatChatShortDate, formatChatShortDateTime, formatChatTime, isToday} from "./chatUtils.js";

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
    }

    /**
     * Initializes the message manager by setting up UI listeners and WebSocket message handlers.
     */
    init() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this));
        this.socketManager.onMessage(this.#handleIncomingMessage.bind(this));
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

    /**
     * Handles messages received from the WebSocket and forwards them to the UI.
     * @param message - The incoming message object.
     * @private
     */
    #handleIncomingMessage(message) {
        // parse the date from ISO timestamp
        const parsedDate = new Date(message.date);
        const formattedDate = isToday(parsedDate) ?
            formatChatTime(parsedDate) :
            formatChatShortDateTime(parsedDate)

        message = {
            ...message,
            date: parsedDate,
            formattedDate: formattedDate
        };

        if (!this.lastMessage || this.#isDateChangedSinceLastMessage(message.date)) {
            this.ui.addDateSeparator(message.date);
        }
        this.lastMessage = message;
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
            const messages = await response.json();
            messages.reverse();
            messages.forEach(message => {
                this.#handleIncomingMessage(message);
            });
        } catch (error) {
            console.error(error);
        }
    }
}