package nz.ac.canterbury.seng302.homehelper.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import nz.ac.canterbury.seng302.homehelper.controller.UploadController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;

import java.io.IOException;

/**
 * Tests for user profile picture upload validation
 */
public class FileUploadValidationTests {

    @Mock
    private UserRepository userRepository;
    private UploadController uploadController;
    MultipartFile file = mock(MultipartFile.class);

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        uploadController = new UploadController(userRepository);
    }

    /**
     * Confirm that the file exists
     */
    @Test
    void checkFileExists_ValidFile_ReturnTrue() {
        Mockito.when(file.isEmpty()).thenReturn(false);
        boolean result = uploadController.checkFileExists(file);
        assertTrue(result);
    }

    /**
     * Properly confirm that user did not select a file
     */
    @Test
    void checkFileExists_EmptyFile_ReturnFalse() {
        Mockito.when(file.isEmpty()).thenReturn(true);
        boolean result = uploadController.checkFileExists(file);
        assertFalse(result);
    }

    /**
     * Check 9MB file is correctly accepted
     */
    @Test
    void checkFileSize_LessThan10MB_ReturnTrue() {
        Mockito.when(file.getSize()).thenReturn(9l * 1024 * 1024);
        boolean result = uploadController.checkFileSize(file);
        assertTrue(result);
    }

    /**
     * Check 10MB file is correctly accepted
     */
    @Test
    void checkFileSize_Exactly10MB_ReturnTrue() {
        Mockito.when(file.getSize()).thenReturn(10l * 1024 * 1024);
        boolean result = uploadController.checkFileSize(file);
        assertTrue(result);
    }

    /**
     * Check 11MB file is correctly rejected
     */
    @Test
    void checkFileSize_Over10MB_ReturnFalse() {
        Mockito.when(file.getSize()).thenReturn(11l * 1024 * 1024);
        boolean result = uploadController.checkFileSize(file);
        assertFalse(result);
    }

    /**
     * Check 110MB file is correctly rejected
     */
    @Test
    void checkFileSize_WayOver10MB_ReturnFalse() {
        Mockito.when(file.getSize()).thenReturn(110l * 1024 * 1024);
        boolean result = uploadController.checkFileSize(file);
        assertFalse(result);
    }

    /**
     * Check filename with .png ending is accepted
     */
    @Test
    void checkFileExtension_PNG_ReturnTrue() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.png");
        boolean result = uploadController.checkFileExtension(file);
        assertTrue(result);
    }

    /**
     * Check filename with .PNG (in caps) ending is accepted
     */
    @Test
    void checkFileExtension_AllCaps_ReturnTrue() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.PNG");
        boolean result = uploadController.checkFileExtension(file);
        assertTrue(result);
    }

    /**
     * Check filename with .png ending is accepted
     */
    @Test
    void checkFileExtension_JPG_ReturnTrue() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.jpg");
        boolean result = uploadController.checkFileExtension(file);
        assertTrue(result);
    }

    /**
     * Check filename with .jpeg ending is accepted
     */
    @Test
    void checkFileExtension_JPEG_ReturnTrue() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.jpeg");
        boolean result = uploadController.checkFileExtension(file);
        assertTrue(result);
    }

    /**
     * Check filename with .png ending is accepted
     */
    @Test
    void checkFileExtension_SVG_ReturnTrue() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.svg");
        boolean result = uploadController.checkFileExtension(file);
        assertTrue(result);
    }

    /**
     * Check filename with .exe ending is rejected
     */
    @Test
    void checkFileExtension_EXE_ReturnFalse() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.exe");
        boolean result = uploadController.checkFileExtension(file);
        assertFalse(result);
    }

    /**
     * Check filename with .pdf ending is rejected
     */
    @Test
    void checkFileExtension_PDF_ReturnFalse() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.pdf");
        boolean result = uploadController.checkFileExtension(file);
        assertFalse(result);
    }

    /**
     * Check filename with .pngg (nonexistent format) ending is rejected
     */
    @Test
    void checkFileExtension_PNGG_ReturnFalse() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.pngg");
        boolean result = uploadController.checkFileExtension(file);
        assertFalse(result);
    }

    /**
     * Check filename with no extension is rejected
     */
    @Test
    void checkFileExtension_NoExtension_ReturnFalse() {
        Mockito.when(file.getOriginalFilename()).thenReturn("test");
        boolean result = uploadController.checkFileExtension(file);
        assertFalse(result);
    }

    /**
     * Test expected filepath is generated for PNG
     */
    @Test
    void createFilePath_ValidIDPNG_Success() throws IOException {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.png");
        String id = "1";
        String result = uploadController.createFilePath(file, id).toString();
        assertEquals("static/images/1.png", result);
    }

    /**
     * Test expected filepath is generated for JPG
     */
    @Test
    void createFilePath_ValidIDJPG_Success() throws IOException {
        Mockito.when(file.getOriginalFilename()).thenReturn("test.jpg");
        String id = "2";
        String result = uploadController.createFilePath(file, id).toString();
        assertEquals("static/images/2.jpg", result);
    }

}
