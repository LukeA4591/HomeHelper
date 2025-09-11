import { SocketManager } from "./socketManager.js";
import { MessageManager } from "./messageManager.js";
import { UI } from "./chatUI.js";


export class ChatHandler {
    constructor(socketManager) {
        this.socketManager = socketManager;
        this.messageHandlers = [];
        this.channelConnectedHandlers = []
    }

    /**
     * Subscribes to a specific chat topic based on the renovation and channel ID. Clients subscribed to this topic will
     * receive messages broadcast to this renovation's channel.
     *
     * @param {number} renovationId - The ID of the renovation.
     * @param {number} channelId - The ID of the chat channel within the renovation.
     */
    async subscribeToChannel(renovationId, channelId) {
        if (!this.socketManager.isConnected) {
            throw new Error("Cannot subscribe: STOMP client not connected");
        }

        const destination = `/topic/renovation/${renovationId}/channel/${channelId}`;
        try {
            this.socketManager.subscriptions[destination] = this.socketManager.stompClient.subscribe(destination, (message) => {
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
     * @param {string} content - The message content to send.
     */
    async sendMessage(content) {
        if (!this.socketManager.isConnected) {
            console.error("Cannot send message: STOMP client not connected");
            return;
        }

        //This object is what gets turned into a java IncomingMessage
        const message = JSON.stringify({
            content,
            channelId: channelId,
            renovationId: renovationId,
            mentions: [1]
        });

        try {
            console.log(`Sending message to channel`);
            this.socketManager.stompClient.publish({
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
     * Registers a handler to be called once a chat channel is successfully connected.
     *
     * @param {Function} handler - Function to run on successful connection.
     */
    onSubscribedToChannel(handler) {
        if (typeof handler !== "function") {
            throw new Error("Channel connect handler must be a function");
        }
        this.channelConnectedHandlers.push(handler);
    }
}

/**
 * Main entry point for the chat system.
 */

const ui = new UI()
const socketManager = new SocketManager()
const chatHandler = new ChatHandler(socketManager)
const messageManager = new MessageManager(ui, chatHandler)

document.addEventListener("DOMContentLoaded",  () => {
    // Register a handler for when the WebSocket connects, then subscribe to renovations channel.
    console.log("hello")
    socketManager.onConnect(() => chatHandler.subscribeToChannel(renovationId, channelId))

    // Initialise the message manager and connect the socket
    messageManager.init();
    socketManager.connect();
})