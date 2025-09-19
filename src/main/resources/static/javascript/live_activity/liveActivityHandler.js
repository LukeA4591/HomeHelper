import { socketManager } from "../chat/socketManager.js";

export class LiveActivityHandler {

    constructor() {
        this.liveActivityHandlers = [];
    }

    async subscribeToChannel(userId) {
        const destination = `/topic/feed/${userId}`
        socketManager.subscribe(
            destination,
            () => {},
            (body) => {
                this.liveActivityHandlers.forEach((handler) => handler(body));
                console.log("Activity received")
            }
        )
    }

    registerLiveActivityHandler(handler) {
        if (typeof handler !== "function") {
            throw new Error("Live activity handler must be a function")
        }
        this.liveActivityHandlers.push(handler)
    }

}

const liveActivityHandler = new LiveActivityHandler()

socketManager.onConnect(() =>
    liveActivityHandler.subscribeToChannel(userId)
)

