
export class SocketManager {
    constructor() {
        this.stompClient = null;
        this.isConnected = false;
        this.subscriptions = {};
        this.connectionHandlers = [];
        this.messageHandlers = [];
        this.presenceHandlers = [];
    }

    connect() {
        this.stompClient = new StompJs.Client({
            // TODO make it work on staging/prod
            brokerURL: 'ws://localhost:8080/test/ws',
            onConnect: this.#onSocketConnect,
            onStompError: this.#onSocketError,
            onWebSocketClose: this.#onSocketDisconnect,
        });
        this.stompClient.activate();
    }

    #onSocketConnect = (frame) => {
        console.log("Socket connected");
        this.isConnected = true;
        this.connectionHandlers.forEach((handler) => handler());
    };

    #onSocketDisconnect = (frame) => {
        console.log("Socket closed");
    };

    #onSocketError = (error) => {
        console.error("Socket error", error);
    };


    // Channel Subscriptions
    async subscribeToChannel(channelId) {
        if (!this.isConnected) {
            throw new Error("Cannot subscribe: STOMP client not connected");
        }

        const destination = `/topic/${channelId}/chat`;
        try {
            this.subscriptions[destination] = this.stompClient.subscribe(destination, (message) => {
                try {
                    const parsedMessage = JSON.parse(message.body);
                    this.messageHandlers.forEach((handler) => handler(parsedMessage));
                } catch (error) {
                    console.error("Error parsing message:", error);
                }
            });
            console.log(`Subscribed to ${destination}`);
        } catch (error) {
            throw new Error(`Failed to subscribe to channel ${channelId}: ${error.message}`);
        }
    }



    // Message Sending
    async sendMessage(content) {
        if (!this.isConnected) {
            throw new Error("Cannot send message: STOMP client not connected");
        }

        const message = JSON.stringify({
            content,
        });

        try {
            console.log(`Sending message to channel`);
            this.stompClient.publish({
                destination: "/app/chat",
                body: message,
            });
            console.log(`Message sent to channel`);
        } catch (error) {
            console.error(`Failed to send message to channel :`, error);
        }
    }

    // Handler Registers
    onMessage(handler) {
        if (typeof handler !== "function") {
            throw new Error("Message handler must be a function");
        }
        this.messageHandlers.push(handler);
    }

    onPresence(handler) {
        if (typeof handler !== "function") {
            throw new Error("Presence handler must be a function");
        }
        this.presenceHandlers.push(handler);
    }

    onConnect(handler) {
        if (typeof handler !== "function") {
            throw new Error("Connect handler must be a function");
        }
        this.connectionHandlers.push(handler);
    }
}