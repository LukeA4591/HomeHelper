import { socketManager } from "./socketManager.js";

export class MentionHandler {
	constructor() {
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
		const destination = `/topic/mention/${userId}`;
		socketManager.subscribe(
			destination,
			() => {},
			(body) => {
				this.mentionHandlers.forEach((handler) => handler(body));
			}
		);
	}
}

/**
 * Main entry point for the mention system.
 */
const mentionHandler = new MentionHandler();

socketManager.onConnect(() =>
	mentionHandler.subscribeToChannel(mentionedUserId)
);
