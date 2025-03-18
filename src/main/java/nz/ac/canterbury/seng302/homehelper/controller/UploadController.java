package nz.ac.canterbury.seng302.homehelper.controller;
import nz.ac.canterbury.seng302.homehelper.HomeHelperApplication;
import nz.ac.canterbury.seng302.homehelper.controller.advice.UserAdvice;
import nz.ac.canterbury.seng302.homehelper.security.CustomAuthenticationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.ServletContext;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Controller for file uploads
 * With significant reference to: https://www.baeldung.com/spring-boot-thymeleaf-image-upload
 */
@Controller
public class UploadController {

    private final HomeHelperApplication homeHelperApplication;

    private final HomeController homeController;

    private final SecurityFilterChain filterChain;

    private final CustomAuthenticationProvider customAuthenticationProvider;

    private final AuthenticationManager authManager;

    Logger logger = LoggerFactory.getLogger(UserAdvice.class);

    private final UserRepository userRepository;

    public UploadController(UserRepository userRepository, AuthenticationManager authManager, CustomAuthenticationProvider customAuthenticationProvider, SecurityFilterChain filterChain, HomeController homeController, HomeHelperApplication homeHelperApplication) {
        this.userRepository = userRepository;
        this.authManager = authManager;
        this.customAuthenticationProvider = customAuthenticationProvider;
        this.filterChain = filterChain;
        this.homeController = homeController;
        this.homeHelperApplication = homeHelperApplication;
    }

    @Autowired
    private ServletContext servletContext;

    // This is the only directory that works; I have no idea why yet
    public static String UPLOAD_DIRECTORY = Paths.get("static", "images").toString();
    // public static String UPLOAD_DIRECTORY = Paths.get(System.getProperty("user.dir"), "uploads";).toString();

    /**
     * Check if a file was actually uploaded or if the user preemptively pressed submit
     * @param file      File to check
     * @return          Boolean result of check
     */
    public boolean checkFileExists(MultipartFile file) {
        if (file.isEmpty()) {
            return false;
        }
        return true;
    }

    /**
     * Check uploaded file is less than 10MB
     * @param file      File to check
     * @return          Boolean result of check
     */
    public boolean checkFileSize(MultipartFile file) {
        // NOTE: The normal method (throwing MaxUploadSizeExceededException) is not working for some reason
        // It never even hits the controller and is seemingly handled somewhere else but I cannot find where

        // catch (MaxUploadSizeExceededException e) {
        //     model.addAttribute("uploadError", "File must be smaller than 10MB.");
        //     return "userPage";
        // }

        if (file.getSize() > 10 * 1024 * 1024) {
            return false;
        }
        return true;
    }

    /**
     * Check extension of uploaded file is allowed (ie. png, jpg/jpeg, or svg)
     * @param file      File to check
     * @return          Boolean result of check
     */
    public boolean checkFileExtension(MultipartFile file) {
        // Get file extension
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());

        // Check if file format is allowed
        // Note: this is basically insecure but robust type-checking seems pretty hard without external libraries
        // Will consider alternative options
        Set<String> allowedFiletypes = Set.of("png", "jpg", "jpeg", "svg");
        if (ext == null || !allowedFiletypes.contains(ext.toLowerCase())) {
            return false;
        }
        return true;
    }

    /**
     * Generates a unique file path for the user based on their email address
     * Since emails are unique, this ensures they will not overwrite another user's image
     * @param file      User's uploaded file
     * @param email     User's email
     * @return          File path to save image to
     */
    public Path createFilePath(MultipartFile file, String email) {
        // Get file extension
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());

        // Create unique file name from user's email
        String id = email.replace("@", "_");
        id = id.replace(".", "_");
        return Paths.get(UPLOAD_DIRECTORY, id + "." + ext);
    }

    /**
     * Save the user's file to machine (automatically overwrites old file if it extsis) and upload file path in database
     * @param file                  File to save
     * @param fileNameAndPath       File path to save to
     * @param email                 User's email
     * @return                      Boolean success or failure
     * @throws IOException          Something went wrong
     */
    public boolean saveFile(MultipartFile file, Path fileNameAndPath, String email) throws IOException {
        try {
            // Save file to directory; automatically overwrites old file if it exists
            Files.write(fileNameAndPath, file.getBytes());

            // Save filepath in DB
            String path = fileNameAndPath.toString().substring(7);
            userRepository.setUserImage(path, email);
        } catch (Exception e) {
            // Something went wrong updating DB
            return false;
        }
        return true;
    }

    /**
     * Endpoint for uploading user profile images
     * @param model          Model (for saving error messages)
     * @param file           File to be uploaded
     * @return               Redirect to userPage
     * @throws IOException   Something went wrong
     */
    @PostMapping("/iconUpload")
    public String uploadImage(Model model, @RequestParam("image") MultipartFile file) throws IOException {
        logger.info("POST: /iconUpload");

        // Check if the user hit upload without selecting a file
        if (!checkFileExists(file)) {
            model.addAttribute("uploadError", "Please select a file to upload.");
            return "userPage";
        } 
    
        // Check if file is too large
        if (!checkFileSize(file)) {
            model.addAttribute("uploadError", "Image must be less than 10MB.");
            return "userPage";
        }

        // Check if file format is allowed (png, jpg, svg)
        if (!checkFileExtension(file)) {
            model.addAttribute("uploadError", "Image must be of type png, jpg, or svg.");
            return "userPage";
        }

        // Get the user's email from the security context
        // Doing this from the model was giving me issues for some reason
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // Create unique file name for image
        Path fileNameAndPath = createFilePath(file, email);

        // Create upload directory if it does not exist
        Files.createDirectories(Paths.get(UPLOAD_DIRECTORY));

        // Save file to directory; automatically overwrites old file if it exists
        if (!saveFile(file, fileNameAndPath, email)) {
            // Update failed for some reason
            model.addAttribute("uploadError", "There was an error adding your image to the database.");
            return "userPage";
        }

        // Redirect to make sure image is updated on the page immediately
        return "redirect:/userPage";
    }
}