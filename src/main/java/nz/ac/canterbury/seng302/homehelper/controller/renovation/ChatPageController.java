package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatPageController {

    @GetMapping("/chat")
    public String showChatPage(Model model) {
        model.addAttribute("activeLink", "chat");
        return "/pages/renovation/chatPage";
    }
}
