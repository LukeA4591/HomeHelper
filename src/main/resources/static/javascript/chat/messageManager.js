export class MessageManager {
    constructor(ui, socketManager) {
        this.ui = ui;
        this.socketManager = socketManager;
    }

    init() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this));
        this.socketManager.onMessage(this.#handleIncomingMessage.bind(this));
    }

    /**
     * Handles outgoing messages, triggered by the UI.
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
     * Handles incoming messages received from the socket.
     * @private
     */
    #handleIncomingMessage(message) {
        const msg = {
            content: message.content,
        };


        this.ui.addMessage(msg);
    }

}