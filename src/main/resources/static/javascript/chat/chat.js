import { SocketManager } from "./socketManager.js";
import { MessageManager } from "./messageManager.js";
import { UI } from "./chatUI.js";


const socketManager = new SocketManager()
const messageManager = new MessageManager()

 document.addEventListener("DOMContentLoaded", async () => {
    await socketManager.connect()
})