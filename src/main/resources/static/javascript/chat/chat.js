import { SocketManager } from "./socketManager.js";
import { MessageManager } from "./messageManager.js";
import { UI } from "./chatUI.js";

/**
 * Main entry point for the chat system.
 */

const ui = new UI()
const socketManager = new SocketManager()
const messageManager = new MessageManager(ui, socketManager)

 document.addEventListener("DOMContentLoaded",  () => {
     // Register a handler for when the WebSocket connects, then subscribe to renovations channel.
     // TODO - Temporary until renovation channels are implemented.
     socketManager.onConnect(() => socketManager.subscribeToChannel(1, 1))

     // Initialise the message manager and connect the socket
     messageManager.init();
     socketManager.connect();
})