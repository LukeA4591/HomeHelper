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
    }

    /**
     * Initializes the message manager by setting up UI listeners and WebSocket message handlers.
     */
    init() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this));
        this.socketManager.onMessage(this.#handleIncomingMessage.bind(this));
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
        const msg = {
            content: message.content,
        };

        this.ui.addMessage(msg);
    }
}