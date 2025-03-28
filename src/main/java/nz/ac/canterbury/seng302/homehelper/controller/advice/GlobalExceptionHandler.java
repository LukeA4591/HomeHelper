package nz.ac.canterbury.seng302.homehelper.controller.advice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;
import java.security.Principal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    private final UserService userService;

    @Autowired
    public GlobalExceptionHandler( UserService userService) {
        this.userService = userService;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)  // You can use other status codes as needed
    public String handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex, Model model, HttpServletRequest request) {
        // You can add attributes to the model to display error messages on the frontend
        Principal userPrincipal = request.getUserPrincipal();
        long id = Long.parseLong(userPrincipal.getName());
        User user = userService.findUserById(id);
        model.addAttribute("user", user);
        model.addAttribute("uploadError", "Image must be less than 10MB.");
        model.addAttribute("isAuthenticated", true);
        return "editUserPage";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNotFound(NoResourceFoundException ex, HttpServletResponse response, Model model) throws IOException {
        model.addAttribute("error", ex.getMessage());
        response.sendRedirect("/notFound");
    }
}
