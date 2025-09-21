/**
 * Manages WebSocket/STOMP connections, subscriptions, and message sending/receiving.
 */
export class SocketManager {
    constructor() {
        this.stompClient = null;
        this.isConnected = false;
        this.subscriptions = {};
        this.connectionHandlers = [];
        this.messageHandlers = [];
        this.channelConnectedHandlers = []
    }

    /**
     * Establishes a connection to the WebSocket broker using STOMP.
     */
    connect() {
        this.stompClient = new StompJs.Client({
            brokerURL: webSocketUrl, // variable passed via thymeleaf
            onConnect: this.#onSocketConnect,
            onStompError: this.#onSocketError,
            onWebSocketClose: this.#onSocketDisconnect,
            withCredentials: true,
        });
        this.stompClient.activate();
    }

    /**
     * Called when the WebSocket connects successfully.
     *
     * @param {Frame} frame - The STOMP connection frame.
     * @private
     */
    #onSocketConnect = (frame) => {
        console.log("Socket connected");
        this.isConnected = true;
        this.connectionHandlers.forEach((handler) => handler());
    };

    /**
     * Called when the WebSocket connection closes.
     *
     * @param {CloseEvent} frame - WebSocket close event.
     * @private
     */
    #onSocketDisconnect = (frame) => {
        console.log("Socket closed");
    };

    /**
     * Called when the STOMP client encounters an error.
     *
     * @param {Object} error - The STOMP error object.
     * @private
     */
    #onSocketError = (error) => {
        console.error("Socket error", error);
    };

    /**
     * Subscribes to a specific chat topic based on the renovation and channel ID. Clients subscribed to this topic will
     * receive messages broadcast to this renovation's channel.
     *
     * @param {number} renovationId - The ID of the renovation.
     * @param {number} channelId - The ID of the chat channel within the renovation.
     */
    async subscribeToChannel(renovationId, channelId) {
        if (!this.isConnected) {
            throw new Error("Cannot subscribe: STOMP client not connected");
        }

        const destination = `/topic/renovation/${renovationId}/channel/${channelId}`;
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
            this.channelConnectedHandlers.forEach((handler) => handler());
        } catch (error) {
            console.error(`Failed to subscribe to channel ${channelId}: ${error.message}`, error)
        }
    }

    /**
     * Sends a message to the server via the STOMP endpoint.
     *
     * @param {Object} content - The message content to send.
     */
    async sendMessage(content) {
        if (!this.isConnected) {
            console.error("Cannot send message: STOMP client not connected");
            return;
        }

        //This object is what gets turned into a java IncomingMessage
        const message = JSON.stringify({
            ...content,
            channelId: channelId,
            renovationId: renovationId,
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

    /**
     * Registers a handler to be called when a message is received.
     *
     * @param {Function} handler - Function that takes the parsed message as argument.
     */
    onMessage(handler) {
        if (typeof handler !== "function") {
            throw new Error("Message handler must be a function");
        }
        this.messageHandlers.push(handler);
    }

    /**
     * Registers a handler to be called once the WebSocket is successfully connected.
     *
     * @param {Function} handler - Function to run on successful connection.
     */
    onConnect(handler) {
        if (typeof handler !== "function") {
            throw new Error("Connect handler must be a function");
        }
        this.connectionHandlers.push(handler);
    }

    /**
     * Registers a handler to be called once a chat channel is successfully connected.
     *
     * @param {Function} handler - Function to run on successful connection.
     */
    onChannelConnect(handler) {
        if (typeof handler !== "function") {
            throw new Error("Channel connect handler must be a function");
        }
        this.connectionHandlers.push(handler);
    }
}