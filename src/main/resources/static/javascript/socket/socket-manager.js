export class SocketManager {
    async connect() {
        this.socket = new WebSocket("ws://localhost:8080/test/ws");
        this.socket.addEventListener("open", this.#onSocketConnect.bind(this))
        this.socket.addEventListener("error", this.#onSocketError.bind(this))
        this.socket.addEventListener("close", this.#onSocketDisconnect.bind(this))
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

    async sendMessage(content) {
        const message = JSON.stringify({content});
        this.socket.send(content);
    }
}