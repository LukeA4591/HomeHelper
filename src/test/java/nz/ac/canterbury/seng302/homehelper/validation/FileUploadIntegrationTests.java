package nz.ac.canterbury.seng302.homehelper.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import nz.ac.canterbury.seng302.homehelper.controller.UploadController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;

@SpringBootTest
public class FileUploadIntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UploadController uploadController;

    @BeforeEach
    public void setUp() {

    }

    /**
     * Successfully upload valid image and save path to database
     * (with help from ChatGPT to prepare the necessary data)
     * @throws IOException
     * @throws NoSuchAlgorithmException 
     * @throws InvalidKeySpecException 
     * @throws IllegalArgumentException 
     */
    @Test
    @Transactional
    void saveImage_IntegrationTest_Success() throws IOException, IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException {
        // Prepare test data
        User user = new User("First", "Last", "t@e.st", "Abc123!!", "Abc123!!");
        userService.addUser(user);
        byte[] imageBytes = { (byte) 137, 80, 78, 71, 13, 10, 26, 10 };
        MultipartFile file = new MockMultipartFile("testImage.png", "testImage.png", "image/png", imageBytes);
        String id = String.valueOf(userService.findUserByEmail("t@e.st").getId());
        Path fileNameAndPath = Paths.get("static/images", id + ".png");

        // Upload
        boolean result = uploadController.saveFile(file, fileNameAndPath, id);

        // Verify
        assertTrue(result);
        assertTrue(Files.exists(fileNameAndPath));
        String savedPath = userRepository.getUserImage("t@e.st").get(0);
        String correctPath = Paths.get("images", id + ".png").toString();
        assertEquals(correctPath, savedPath);

        // Cleanup
        Files.deleteIfExists(fileNameAndPath);
    }
    
}
