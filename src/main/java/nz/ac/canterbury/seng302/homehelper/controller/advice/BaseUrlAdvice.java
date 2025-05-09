package nz.ac.canterbury.seng302.homehelper.controller.advice;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * ControllerAdvice that injects common model attributes into every controller.
 */
@ControllerAdvice
public class BaseUrlAdvice {

    /**
     * Adds the current context path as the baseUrl attribute to the given model.
     *
     * @param model the Model into which the baseUrl will be added
     */
    @ModelAttribute
    public void baseUrlAttribute(Model model) {
        String baseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .build()
                .toUriString();
        model.addAttribute("baseUrl", baseUrl);
    }
}
