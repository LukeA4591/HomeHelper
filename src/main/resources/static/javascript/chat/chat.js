import { SocketManager } from "./socketManager.js";
import { MessageManager } from "./messageManager.js";
import { UI } from "./chatUI.js";

const ui = new UI()
const socketManager = new SocketManager()
const messageManager = new MessageManager(ui, socketManager)

 document.addEventListener("DOMContentLoaded",  () => {
     socketManager.onConnect(() => socketManager.subscribeToChannel(1))

     messageManager.init();
     socketManager.connect();

})