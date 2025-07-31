package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.socket.TextMessage;

@Controller
public class ChatController {

    @GetMapping("/renovation/{renovationId}/chat")
    public String getChat(@PathVariable String renovationId) {
        return "pages/renovation/chatPage";
    }

    @MessageMapping("/chat")
    @SendTo("/{renovationId}/chat")
    public OutgoingMessage sendMessage(@PathVariable String renovationId, IncomingMessage message) {
        return new OutgoingMessage(message.getContent());
    }
}
