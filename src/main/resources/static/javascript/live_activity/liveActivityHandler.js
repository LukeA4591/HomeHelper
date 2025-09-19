import { socketManager } from "../chat/socketManager.js";
import { LiveActivityController } from "./liveActivityController.js";
import {LiveActivityUI} from "./liveActivityUI.js";


export class LiveActivityHandler {

    constructor() {
        this.liveActivityHandlers = [];
    }

    async subscribeToChannel(userId) {
        const destination = `/topic/feed/${userId}`
        console.log(destination)
        socketManager.subscribe(
            destination,
            () => {
                console.log("Activity socket connected")
            },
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
const liveActivityUI = new LiveActivityUI()
const liveActivityController = new LiveActivityController(liveActivityUI, liveActivityHandler)

socketManager.onConnect(() =>
    liveActivityHandler.subscribeToChannel(userId)
)

liveActivityController.init()

