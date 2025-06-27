package nz.ac.canterbury.seng302.homehelper.controller.advice;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import nz.ac.canterbury.seng302.homehelper.utility.UriBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

@ControllerAdvice
public class PaginationExceptionHandler {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final AppConfig appConfig;

    @Autowired
    public PaginationExceptionHandler(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @ExceptionHandler(PaginationException.class)
    public String handlePaginationException(
            PaginationException exception,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        UriComponentsBuilder builder = UriBuilder
                .fromRequest(appConfig, request)
                .replaceQueryParam("gotoPage");

        // if the error came from a gotoPage input, redirect back with an error message.
        // otherwise, redirect to the valid resolved page (e.g., page 1).
        if (exception.isGotoPage()) {
            redirectAttributes.addFlashAttribute("pageError", exception.getMessage());
            builder.replaceQueryParam("gotoPage");
        } else {
            // cant remember what this was for :(
            builder.replaceQueryParam("page");
        }

        String url = builder.toUriString();
        logger.info("Handling pagination exception by redirecting to {}", url);
        return "redirect:" + url;
    }
}
