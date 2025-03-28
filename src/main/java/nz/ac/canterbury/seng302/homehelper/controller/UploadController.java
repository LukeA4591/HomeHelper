package nz.ac.canterbury.seng302.homehelper.controller;
import nz.ac.canterbury.seng302.homehelper.controller.advice.UserAdvice;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

import nz.ac.canterbury.seng302.homehelper.validation.ImageValidation;

/**
 * Controller for file uploads
 * With significant reference to: https://www.baeldung.com/spring-boot-thymeleaf-image-upload
 */
@Controller
public class UploadController {

    Logger logger = LoggerFactory.getLogger(UserAdvice.class);

    private final UserRepository userRepository;

    @Autowired
    public UploadController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static String UPLOAD_DIRECTORY = Paths.get("static", "images").toString();
    // public static String UPLOAD_DIRECTORY = Paths.get(System.getProperty("user.dir"), "uploads";).toString();

    /**
     * Save the user's file to machine (automatically overwrites old file if it exists) and upload file path in database
     * @param file                  File to save
     * @param fileNameAndPath       File path to save to
     * @param id                    User's ID number
     * @return                      Boolean success or failure
     * @throws IOException          Something went wrong
     */
    public boolean saveFile(MultipartFile file, Path fileNameAndPath, String id) throws IOException {
        try {
            // Save file to directory; automatically overwrites old file if it exists
            Files.write(fileNameAndPath, file.getBytes());

            // Save filepath in DB
            String path = fileNameAndPath.toString().substring(7);
            userRepository.setUserImage(path, id);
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
        if (!ImageValidation.checkFileExists(file)) {
            model.addAttribute("uploadError", "Please select a file to upload.");
            return "editUserPage";
        } 
    
        // Check if file is too large
        if (!ImageValidation.checkFileSize(file)) {
            model.addAttribute("uploadError", "Image must be less than 10MB.");
            return "editUserPage";
        }

        // Check if file format is allowed (png, jpg, svg)
        if (!ImageValidation.checkFileExtension(file)) {
            model.addAttribute("uploadError", "Image must be of type png, jpg, or svg.");
            return "editUserPage";
        }

        // Get the user's id from the security context
        // Doing this from the model was giving me issues for some reason
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        // Create unique file name for image
        Path fileNameAndPath = ImageValidation.createFilePath(file, id);

        // Create upload directory if it does not exist
        Files.createDirectories(Paths.get(UPLOAD_DIRECTORY));

        // Save file to directory; automatically overwrites old file if it exists
        boolean result = saveFile(file, fileNameAndPath, id);
        if (!result) {
            // Update failed for some reason
            model.addAttribute("uploadError", "There was an error adding your image to the database.");
            return "editUserPage";
        }

        // Redirect to make sure image is updated on the page immediately
        return "redirect:/userPage";
    }
}