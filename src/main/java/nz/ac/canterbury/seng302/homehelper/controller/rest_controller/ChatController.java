package nz.ac.canterbury.seng302.homehelper.controller.rest_controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/liveChat")
public class ChatController {

    private final List<String> messages = new CopyOnWriteArrayList<>();

    @PostMapping("/send")
    public ResponseEntity<Void> sendMessage(@RequestBody String message) {
        messages.add(message);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/messages")
    public List<String> getMessages() {
        return messages;
    }
}
