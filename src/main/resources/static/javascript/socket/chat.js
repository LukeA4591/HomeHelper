import {SocketManager} from "./socket-manager";

class ChatHandler {
    constructor() {
        this.socketManager = new SocketManager();
    }

    setup() {
        this.socketManager.connect();
    }
}

const chatHandler = new ChatHandler()


document.addEventListener("DOMContentLoaded", () => {
    chatHandler.setup();
})