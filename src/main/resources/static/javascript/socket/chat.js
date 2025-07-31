import {SocketManager} from "./socket-manager.js";
import {UI} from "./ui.js";
import {MessageManager} from "./message-manager.js";

class ChatHandler {
    constructor() {
        this.ui = new UI();
        this.socketManager = new SocketManager();
        this.messageManager = new MessageManager(this.ui, this.socketManager);
    }

    setup() {
        this.socketManager.connect()
            .then(() => {
                this.messageManager.setup();
            });
    }
}

const chatHandler = new ChatHandler()


document.addEventListener("DOMContentLoaded", () => {
    chatHandler.setup();
})