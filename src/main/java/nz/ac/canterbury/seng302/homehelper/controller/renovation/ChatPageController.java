package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ChatPageController {

    @GetMapping("/renovation/{renovationId}/chat")
    public String getChat(@PathVariable String renovationId) {
        return "pages/renovation/chatPage";
    }

}
