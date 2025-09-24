/**
 * Handles the coordination between the activity UI and the activity handler that interfaces with the websockets
 */
export class LiveActivityController {

    /**
     * @param  {LiveActivityUI} ui - The UI instance used to display activity
     * @param {LiveActivityHandler} liveActivityHandler - handles sending and receiving activity through the websockets
     */
    constructor(ui, liveActivityHandler) {
        this.ui = ui;
        this.liveActivityHandler = liveActivityHandler;
    }

    /**
     * Initializes the activity controller by setting up UI listeners and Websocket activity handlers
     */
    init() {
        // TODO Initialise activity UI with handler to load previous activities
        // this.ui.initActivityUI(
        //     this.#loadPreviousActivity.bind(this)
        // )
        this.liveActivityHandler.registerLiveActivityHandler(this.#handleIncomingActivity.bind(this))
    }

    /**
     * Handles activity received from the activityHandler and forwards them to the UI
     * @param activity - The incoming activity object
     */
    #handleIncomingActivity(activity) {
        // TODO implement updating live activity feed container
        this.ui.addActivityItem(activity);
    }

    /**
     * Loads all previous activities
     *
     * @returns {Promise<void>} Resolves when all previous activities have been fetched and processed
     */
    async #loadPreviousActivity() {
        // TODO load previous activities
    }

}