export class MessageManager {
    constructor(ui, socketManager) {
        this.ui = ui;
        this.socketManager = socketManager;
    }

    setup() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this));
        this.socketManager.addMessageHandler(this.#handleIncomingMessage.bind(this))
    }

    async #handleOutgoingMessage(message) {
        try {
            await this.socketManager.sendMessage(message);
        } catch (error) {
            console.error("Failed to send message", error);
        }
    }

    #handleIncomingMessage(message) {
        this.ui.addMessage(message);
    }
}