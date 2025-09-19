export class LiveActivityController {

    constructor(ui, liveActivityHandler) {
        this.ui = ui;
        this.liveActivityHandler = liveActivityHandler;
    }

    init() {
        // this.ui.initActivityUI(
        //     this.#loadPreviousActivity.bind(this)
        // )
        this.liveActivityHandler.registerLiveActivityHandler(this.#handleIncomingActivity.bind(this))
    }

    #handleIncomingActivity(activity) {
        // TODO implement updating live activity feed container
        console.log("Activity received")
    }

    async #loadPreviousActivity() {
        // TODO load previous activities
    }

}