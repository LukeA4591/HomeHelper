package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class RenovationValidationTests {

    /* invalid renovation names */
    @Test
    void testInvalid_renovationName_empty() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_EMPTY_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_whitespace() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "     ", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_EMPTY_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_specialCharacters() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "Invalid@Name!", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_INVALID_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_matchingExistingRenovation() {
        // make the renovation repository return a renovation to simulate a renovation with the same name existing
        String renovationName = "My Renovation";
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByNameandUser(Mockito.anyString(), Mockito.eq(user)))
                .thenReturn(Optional.of(new Renovation(renovationName, "Description")));

        String errors = RenovationValidation.validateRenovationName(renovationRepository, renovationName, -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_NOT_UNIQUE_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_matchingExistingRenovationWithLeadingWhitespace() {
        // make the renovation repository return a renovation to simulate a renovation with the same name existing
        String renovationName = "My Renovation";
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByNameandUser(Mockito.anyString(), Mockito.eq(user)))
                .thenReturn(Optional.of(new Renovation(renovationName, "Description")));
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "   " + renovationName, -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_NOT_UNIQUE_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_matchingExistingRenovationWithTrailingWhitespace() {
        // make the renovation repository return a renovation to simulate a renovation with the same name existing
        String renovationName = "My Renovation";
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByNameandUser(Mockito.anyString(), Mockito.eq(user)))
                .thenReturn(Optional.of(new Renovation(renovationName, "Description")));
        String errors = RenovationValidation.validateRenovationName(renovationRepository, renovationName + "   ", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_NOT_UNIQUE_MESSAGE, errors);
    }

    @Test
    void testInvalid_renovationName_emojis() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        // Cool Reno 😎
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "Cool Reno \uD83D\uDE0E", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_INVALID_MESSAGE, errors);
    }

    /* valid renovation names */
    @Test
    void testValidRenovationName_allowedPunctuation() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString())).thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, ". ,-'", -1, user);
        assertEquals(RenovationValidation.RENOVATION_NAME_INVALID_MESSAGE, errors);
    }

    @Test
    void testValid_renovationName_notMatchingExistingRenovation() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "My Renovation 2", -1, user);
        assertEquals("", errors);
    }

    @Test
    void testValid_renovationName_allowedWithHyphensDotsCommas() {
        // make the renovation repository return null to simulate a renovation with the same name not existing
        RenovationRepository renovationRepository = Mockito.mock(RenovationRepository.class);
        when(renovationRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.empty());
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        String errors = RenovationValidation.validateRenovationName(renovationRepository, "my renovation.2-0", -1, user);
        assertEquals("", errors);
    }

    /* invalid room names */
    @Test
    void testInvalid_roomName_empty() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName("");
        assertEquals(RenovationValidation.ROOM_NAME_EMPTY_MESSAGE, errors);
    }

    @Test
    void testInvalid_roomName_whitespace() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName("");
        assertEquals(RenovationValidation.ROOM_NAME_EMPTY_MESSAGE, errors);
    }

    @Test
    void testInvalid_roomName_specialCharacters() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName("Invalid@Name!");
        assertEquals(RenovationValidation.ROOM_NAME_INVALID_MESSAGE, errors);
    }

    @Test
    void testInvalid_roomName_emojis() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        // Cool Room 😎
        String errors = RenovationValidation.validateRoomName("Cool Room \uD83D\uDE0E");
        assertEquals(RenovationValidation.ROOM_NAME_INVALID_MESSAGE, errors);
    }

    /* valid room names */
    @Test
    void testValidRoomName_allowedPunctuation() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName(". ,-'");
        assertEquals(RenovationValidation.ROOM_NAME_INVALID_MESSAGE, errors);
    }

    @Test
    void testValid_roomName_notMatchingExistingRenovation() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName("My Room 2");
        assertEquals("", errors);
    }

    @Test
    void testValid_roomName_allowedWithHyphensDotsCommas() {
        // make a renovation return an empty list to simulate no rooms being added to the renovation
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of());

        String errors = RenovationValidation.validateRoomName("my renovation.2-0");
        assertEquals("", errors);
    }

    @Test
    void testValid_roomName_nonMatchingExistingRooms() {
        Renovation renovation = Mockito.mock(Renovation.class);
        when(renovation.getRooms()).thenReturn(List.of(
                new Room(renovation, "Room 1"),
                new Room(renovation, "Room 2")));

        String errors = RenovationValidation.validateRoomName("Room 3");
        assertEquals("", errors);
    }

    /* invalid renovation description */
    @Test
    void testInvalid_renovationDescription_oneCharTooLong() {
        // description with 1 more character than the limit
        String description = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT + 1);
        String error = RenovationValidation.validateRenovationDescription(description);
        assertEquals(RenovationValidation.RENOVATION_DESCRIPTION_TOO_LONG_MESSAGE, error);
    }

    @Test
    void testInvalid_renovationDescription_twiceCharTooLong() {
        // description with 1 more character than the limit
        String description = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT * 2);
        String error = RenovationValidation.validateRenovationDescription(description);
        assertEquals(RenovationValidation.RENOVATION_DESCRIPTION_TOO_LONG_MESSAGE, error);
    }

    /* valid renovation description */
    @Test
    void testValid_renovationDescription_empty() {
        String error = RenovationValidation.validateRenovationDescription("");
        assertEquals("", error);
    }

    @Test
    void testValid_renovationDescription_exactLimit() {
        // description with number characters that match the limit
        String description = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT);
        String error = RenovationValidation.validateRenovationDescription(description);
        assertEquals("", error);
    }

    @Test
    void testValid_renovationDescription_halfLimit() {
        // description with number characters that match the limit
        String description = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT / 2);
        String error = RenovationValidation.validateRenovationDescription(description);
        assertEquals("", error);
    }

    @Test
    void testValid_taskName_Correct() {
        String taskName = "Cool Task";
        assertEquals("", RenovationValidation.validateTaskName(taskName));
    }

    @Test
    void testValid_taskName_hasComa() {
        String taskName = "Cool Task'";
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals("", error);
    }

    @Test
    void testValid_taskName_hasInvalidHash() {
        String taskName = "#Cool Task";
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals(RenovationValidation.TASK_NAME_INVALID_MESSAGE, error);
    }

    @Test
    void testValid_taskName_hasNumber() {
        String taskName = "Cool Task123";
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals("", error);
    }

    @Test
    void testValid_taskName_hasInvalidEmoji() {
        String taskName = "Cool Task";
        taskName += new String(Character.toChars(0x1F349));
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals(RenovationValidation.TASK_NAME_INVALID_MESSAGE, error);
    }

    @Test
    void testValid_taskName_empty() {
        String taskName = "";
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals(RenovationValidation.TASK_NAME_INVALID_MESSAGE, error);
    }

    @Test
    void testValid_taskName_hasDots() {
        String taskName = "Cool.Task";
        String error = RenovationValidation.validateTaskName(taskName);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDescription_correct() {
        String taskDescription = "Cool Description";
        String error = RenovationValidation.validateTaskDescription(taskDescription);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDescription_oneCharTooLong() {
        String taskDescription = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT + 1);
        String error = RenovationValidation.validateTaskDescription(taskDescription);
        assertEquals(RenovationValidation.TASK_DESCRIPTION_TOO_LONG_MESSAGE, error);
    }

    @Test
    void testValid_taskDescription_exactCharCount() {
        String taskDescription = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT);
        String error = RenovationValidation.validateTaskDescription(taskDescription);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDescription_empty() {
        String taskDescription = "";
        String error = RenovationValidation.validateTaskDescription(taskDescription);
        assertEquals(RenovationValidation.TASK_DESCRIPTION_EMPTY_MESSAGE, error);
    }

    @Test
    void testValid_taskDescription_hasEmoji() {
        String taskDescription = "Cool Description";
        taskDescription += new String(Character.toChars(0x1F349));
        String error = RenovationValidation.validateTaskDescription(taskDescription);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDueDate_correct() {
        LocalDate today = LocalDate.now(); // Get today's date
        LocalDate dueDate = today.plusDays(1);
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = dueDate.format(dateTimeFormatter);// Add one day to today
        String error = RenovationValidation.validateTaskDueDate(formattedDate);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDueDate_today() {
        LocalDate dueDate = LocalDate.now();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = dueDate.format(dateTimeFormatter);
        System.out.println(formattedDate);// Get today's date
        String error = RenovationValidation.validateTaskDueDate(formattedDate);
        assertEquals("", error);
    }

    @Test
    void testValid_taskDueDate_past() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(1);
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = dueDate.format(dateTimeFormatter);
        String error = RenovationValidation.validateTaskDueDate(formattedDate);
        assertEquals(RenovationValidation.TASK_DUE_DATE_IN_PAST_MESSAGE, error);
    }

    @Test
    void testValid_taskDueDate_yearHasFiveDigits() {
        String date = "10000-01-01";
        String error = RenovationValidation.validateTaskDueDate(date);
        assertEquals(RenovationValidation.TASK_DUE_DATE_WRONG_FORM, error);
    }
}
