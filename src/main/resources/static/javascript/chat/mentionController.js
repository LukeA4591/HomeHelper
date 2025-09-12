import {
    formatChatShortDateTime,
    formatChatTime,
    isDifferentDate,
    isToday,
} from "./chatUtils.js";

/**
 * Handles the coordination between the mention UI and the mention handler that interfaces
 * with the websockets
 */
export class MentionController {
    /**
     * @param {UI} ui - The UI instance used to display mention notifications
     * @param {MentionHandler} mentionHandler - handles sending and receiving mentions through the websockets
     */
    constructor(ui, mentionHandler) {
        this.ui = ui;
        this.mentionHandler = mentionHandler;

    }

    /**
     * Initializes the mention controller by setting up UI listeners and WebSocket mention handlers.
     */
    init() {
        //TODO Initialise mentions UI with handler to load previous mentions (see below)

        // this.ui.initMentionsUI(
        //     this.#loadPreviousMentions.bind(this)
        // );
        this.mentionHandler.registerMentionHandler(this.#handleIncomingMention.bind(this));
    }

    /**
     * Handles mentions received from the mentionHandler and forwards them to the UI.
     * @param mention - The incoming mention object.
     * @private
     */
    #handleIncomingMention(mention) {
        //TODO call UI method that will display the notif in the drop down and/or notification
    }


    /**
     * Loads the all unseen mentions
     *
     * @returns {Promise<void>} Resolves when all unseen mentions have been fetched and processed
     */
    async #loadPreviousMentions() {
        //TODO load unseen mention history in the drop down
    }

}
