package nz.ac.canterbury.seng302.homehelper.controller.advice;

import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Global controller advice that injects common URL-related attributes into the model
 * for all controllers in the application.
 */
@ControllerAdvice
public class BaseUrlAdvice {

    private final AppConfig appConfig;

    /**
     * Constructs a BaseUrlAdvice with the given application configuration.
     *
     * @param appConfig the application configuration component used to retrieve URL values
     */
    public BaseUrlAdvice(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    /**
     * Adds the base URL and full base URL to the given Model.
     *
     * @param model the model to which the base URL attributes are added
     */
    @ModelAttribute
    public void addBaseUrl(Model model) {
        model.addAttribute("baseUrl", appConfig.getBaseUrl());
        model.addAttribute("fullBaseUrl", appConfig.getFullBaseUrl());
    }
}
