import {socketManager} from "./socketManager.js";


export class MentionHandler {
    constructor(socketManager) {
        this.socketManager = socketManager;
        this.mentionHandlers = [];
    }

    /**
     * Subscribes to a user specific channel based on the user id.
     * The client that subscribes to this channel with be the user associated with this id, and they will receive
     * notifications of when they have been mentioned in a chat
     *
     * @param {number} userId - the id of the user being mentioned (and thus, receiving the message)
     */
    async subscribeToChannel(userId) {
        if (!this.socketManager.isConnected) {
            throw new Error("Cannot subscribe: STOMP client not connected");
        }

        const destination = `/topic/mention/${userId}`;
        try {
            this.socketManager.subscriptions[destination] = this.socketManager.stompClient.subscribe(destination, (mention) => {
                try {
                    console.log("message received")
                    const parsedMessage = JSON.parse(mention.body);
                    this.mentionHandlers.forEach((handler) => handler(parsedMessage));
                } catch (error) {
                    console.error("Error parsing message:", error);
                }
            });
            console.log(`Subscribed to ${destination}`);
        } catch (error) {
            console.error(`Failed to subscribe to channel: ${error.message}`, error)
        }
    }
}

const mentionHandler = new MentionHandler(socketManager)

document.addEventListener("DOMContentLoaded",  () => {
    socketManager.onConnect(() => mentionHandler.subscribeToChannel(mentionedUserId))

    // Initialise the message manager and connect the socket
    socketManager.connect();
})