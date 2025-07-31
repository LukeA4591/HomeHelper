export class SocketManager {
    constructor() {
        this.messageHandlers = []
    }

    async connect() {
        this.socket = new WebSocket("ws://localhost:8080/test/ws");
        this.socket.addEventListener("open", this.#onSocketConnect.bind(this))
        this.socket.addEventListener("error", this.#onSocketError.bind(this))
        this.socket.addEventListener("close", this.#onSocketDisconnect.bind(this))
        this.socket.addEventListener("message", this.#onSocketReceiveMessage.bind(this))
    }

    #onSocketConnect() {
        console.log("Socket connected");
    }

    #onSocketError(error) {
        console.error("Socket error", error);
    }

    #onSocketDisconnect() {
        console.log("Socket disconnected");
    }

    #onSocketReceiveMessage(event) {
        const content = event.data;
        this.messageHandlers.forEach((handler) => handler(content))
    }

    async sendMessage(content) {
        this.socket.send(content);
    }

    addMessageHandler(messageHandler) {
        this.messageHandlers.push(messageHandler);
    }
}