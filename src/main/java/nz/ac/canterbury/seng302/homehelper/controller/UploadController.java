package nz.ac.canterbury.seng302.homehelper.controller;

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

/**
 * Controller for file uploads
 * With significant reference to: https://www.baeldung.com/spring-boot-thymeleaf-image-upload
 */
@Controller
public class UploadController {

    private final UserRepository userRepository;

    public UploadController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Don't know what directory is better to use; will probably change once we are deploying to the production server anyway
    // public static String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "/uploads";
    public static String UPLOAD_DIRECTORY = Paths.get("static", "images", "user_icons").toString();

    /**
     * Endpoint for uploading user profile images
     * @param model     Model (for saving error messages)
     * @param file      File to be uploaded
     * @return          Redirect to userPage
     * @throws IOException
     */
    @PostMapping("/iconUpload")
    public String uploadImage(Model model, @RequestParam("image") MultipartFile file) throws IOException {

        // TODO: limit max filesize (check link above for assistance); validate file format !!

        StringBuilder fileNames = new StringBuilder();
        Path fileNameAndPath = Paths.get(UPLOAD_DIRECTORY, file.getOriginalFilename());

        // Create upload directory if it does not exist
        Files.createDirectories(Paths.get(UPLOAD_DIRECTORY));

        // Save file to directory
        fileNames.append(file.getOriginalFilename());
        Files.write(fileNameAndPath, file.getBytes());

        // Get the user's email from the security context
        // Doing this from the model was giving me issues for some reason
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            // Save filepath in DB
            String path = fileNameAndPath.toString().substring(7);
            userRepository.setUserImage(path, email);
        } catch (Exception e) {
            // Something went wrong updating DB
            model.addAttribute("uploadError", "There was an error adding your image to the database.");
            e.printStackTrace();
            return "userPage";
        }

        // Redirect to make sure image is updated on the page immediately
        return "redirect:/userPage";
    }
}