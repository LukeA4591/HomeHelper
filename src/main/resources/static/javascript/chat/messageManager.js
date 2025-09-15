import {formatChatFullDate, formatChatShortDateTime, formatChatTime, isDifferentDate, isToday} from "./chatUtils.js";

/**
 * Handles the coordination between the chat UI and the WebSocket socket manager.
 */
export class MessageManager {
    /**
     * @param {UI} ui - The UI instance used to display messages and register events.
     * @param {SocketManager} socketManager - The WebSocket manager used to send and receive messages.
     */
    constructor(ui, socketManager) {
        this.ui = ui;
        this.socketManager = socketManager;
        this.lastMessage = null;
        this.topMessage = null;
        this.isLoadingPreviousMessages = false;
        this.loadedAllMessages = false;
    }

    /**
     * Initializes the message manager by setting up UI listeners and WebSocket message handlers.
     */
    init() {
        this.ui.initMessagesUI(this.#handleOutgoingMessage.bind(this), this.#loadPreviousMessages.bind(this));
        this.socketManager.onMessage(this.#handleIncomingRawMessage.bind(this));
        this.socketManager.onChannelConnect(this.#loadMessageHistory.bind(this));
    }

    /**
     * Handles messages sent from the UI and forwards them through the socket.
     * @param {string} message - The message content to send.
     * @private
     */
    async #handleOutgoingMessage(message) {
        /*let mentionList = [];
        for (const element of message) {
            if (element === '@') {
                mentionList.push({
                    userId: selectedMemberId,
                    startPosition: mentionStartPosition,
                    endPosition: mentionStartPosition + selectedMemberName.length
                });
            }
        }*/

        try {
            const mentionList = window.mentions || [];
            const msg = {
                content: message,
                mentions: mentionList
            }
            await this.socketManager.sendMessage(msg);
            window.mentions = mentionList;
        } catch (error) {
            console.error("Failed to send message:", error);
        }
    }

    /**
     * Parses the raw incoming message's dates.
     * @param message  - The parsed incoming message object.
     * @returns 
     */
    #parseMessage(message) {
        // parse the date from ISO timestamp
        const parsedDate = new Date(message.date);
        const formattedDate = isToday(parsedDate) ?
            formatChatTime(parsedDate) :
            formatChatShortDateTime(parsedDate)

        return message = {
            ...message,
            date: parsedDate,
            formattedDate: formattedDate
        };
    }

    /**
     * Handles a raw message received from the WebSocket. Parses then forwards to
     * the incoming message handler.
     * @param message - The raw incoming message object.
     * @private
     */
    #handleIncomingRawMessage(message) {
        message = this.#parseMessage(message);
        this.#handleIncomingMessage(message);
    }

    /**
     * Handles messages received from the WebSocket and forwards them to the UI.
     * @param message - The incoming message object.
     * @private
     */
    #handleIncomingMessage(message) {
        if (!this.lastMessage || this.#isDateChangedSinceLastMessage(message.date)) {
            this.ui.addDateSeparator(message.date);
        }
        this.lastMessage = message;
        this.ui.addMessage(message);
    }

    #handleIncomingPreviousMessages(messages) {
        // remove the first element in message container which will always be a date seperator
        this.ui.messagesContainer.removeChild(this.ui.messagesContainer.firstElementChild);

        const elements = []

        // push a date separator to the first message in the block - this is what will be deleted by
        // removing the first element child above when loading more previous messages
        const firstMessageInBlock = messages[0]
        elements.push(this.ui.createDateSeparator(firstMessageInBlock.date))

        for (let i = 0; i < messages.length; i++) {
            const message = messages[i];
            const nextMessage = messages[i + 1]
            elements.push(this.ui.createMessageElement(message));

            // if the next message exists and is on a different date, add a date separator
            if (nextMessage && isDifferentDate(message.date, nextMessage.date)) {
                elements.push(this.ui.createDateSeparator(nextMessage.date))
            }
        }

        // If the latest message in the block is on a different date than the top message currently rendered,
        // add a date separator for the first message to mark the boundary
        const latestMessageInBlock = messages[messages.length - 1];
        if (isDifferentDate(latestMessageInBlock.date, this.topMessage.date)) {
            elements.push(this.ui.createDateSeparator(this.topMessage.date))        
        }

        // prepend adds all of the elements to the top of the messages container
        this.ui.messagesContainer.prepend(...elements)
    }

    /**
     * Determines whether the given message's date differs from the date of the last message.
     *
     * @param {Date} date - The date of the incoming message to compare against the last message's date.
     * @returns {boolean} True if the incoming message's date is different from the last message's date; otherwise, false.
     */
    #isDateChangedSinceLastMessage(date) {
        return isDifferentDate(date, this.lastMessage.date);
    }


    /**
     * Loads the full message history for the current chat channel.
     *
     * @returns {Promise<void>} Resolves when all messages have been fetched and processed
     */
    async #loadMessageHistory(){

        try{
            const response = await fetch(baseUrl + '/chat/' + channelId + '/history')
            let messages = await response.json();
            messages = messages.map((message) => this.#parseMessage(message))
            messages.reverse();

            this.ui.clearAllMessages();
            this.lastMessage = null;

            messages.forEach(message => {
                this.#handleIncomingMessage(message);
            });
            
            if (messages.length > 0) {
                this.topMessage = messages[0];
            }
        } catch (error) {
            console.error(error);
        }
    }

    /**
     * Loads previous message history for the current chat channel.
     * 
     * @returns {Promise<void>} Resolves when all messages have been fetched and processed
     */
    async #loadPreviousMessages() {
        if (!this.topMessage) {
            // there are no messages in the channel
            this.loadedAllMessages = true;
        }
        if (this.isLoadingPreviousMessages || this.loadedAllMessages) {
            return;
        }

        this.isLoadingPreviousMessages = true;


        try {
            const params = new URLSearchParams();
            params.append('lastMessageId', this.topMessage.id);
            params.append('lastMessageTimestamp', this.topMessage.date.toISOString());
            
            const url = baseUrl + '/chat/' + channelId + "/previous" + "?" + params.toString();
            const response = await fetch(url)
            let messages = await response.json();
            messages = messages.map((message) => this.#parseMessage(message))
            messages.reverse();
            
            if (messages.length > 0) {
                this.#handleIncomingPreviousMessages(messages);
                this.topMessage = messages[0];
            } else {
                this.loadedAllMessages = true;
            }
        } catch (error) {
            console.error(error);
        } finally {
            this.isLoadingPreviousMessages = false;
        }
    }
}