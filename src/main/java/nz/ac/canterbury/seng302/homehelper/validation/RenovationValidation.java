package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;

import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.validation.Validation.isNameValid;

/**
 * A utility class for validating renovation records and room names. This class provides methods to validate the
 * attributes of a renovation record, including renovation names, room names, and descriptions, based on defined
 * constraints.
 */
public class RenovationValidation {
    /* Maximum allowed length for a renovation description. */
    public static int RENOVATION_DESCRIPTION_CHAR_LIMIT = 512;

    /* Renovation validation and messages as per acceptance criteria */
    public static final String RENOVATION_NAME_EMPTY_MESSAGE = "Renovation record room name cannot be empty";
    public static final String RENOVATION_NAME_NOT_UNIQUE_MESSAGE = "Renovation record room name is not unique";
    public static final String RENOVATION_NAME_INVALID_MESSAGE = "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes";
    public static final String RENOVATION_DESCRIPTION_TOO_LONG = "Renovation record description must be " + RENOVATION_DESCRIPTION_CHAR_LIMIT + " characters or less";

    /* Room validation messages as per acceptance criteria */
    public static final String ROOM_NAME_EMPTY_MESSAGE = "Renovation record room name cannot be empty";
    public static final String ROOM_NAME_NOT_UNIQUE_MESSAGE = "Renovation record room name is not unique";
    public static final String ROOM_NAME_INVALID_MESSAGE = "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes";

    /**
     * Adds error messages to a list of errors to validate if a room name is too long, empty, or contains
     * characters that are not a space or alphanumeric
     *
     * @param roomName name of the room
     * @param renovation renovation that the room is being added to.
     */
    public static String validateRoomName(String roomName, Renovation renovation) {
        List<String> errors = new ArrayList<>();
        if (roomName.isEmpty()) {
            errors.add(ROOM_NAME_EMPTY_MESSAGE);
        }
        if (!isNameValid(roomName)) {
            errors.add(ROOM_NAME_INVALID_MESSAGE);
        }
        if (renovation.getRooms().stream().anyMatch(room -> room.getName().equalsIgnoreCase(roomName))) {
            errors.add(ROOM_NAME_NOT_UNIQUE_MESSAGE);
        }
        return String.join("\n", errors);
    }

    /**
     * Returns an error message if the renovation record description is not valid (too long)
     *
     * @param renovationDescription the renovation description to be validated
     * @return a string containing the error message
     */
    public static String validateRenovationDescription(String renovationDescription) {
        List<String> errors = new ArrayList<>();
        if (renovationDescription.length() > RENOVATION_DESCRIPTION_CHAR_LIMIT ) {
            errors.add(RENOVATION_DESCRIPTION_TOO_LONG);
        }
        return String.join("\n", errors );
    }


    /**
     * Returns an error message if the renovation record name is not valid (too long)
     *
     * @param renovationName the renovation name to be validated
     * @param renovationId the id of the renovation to be validated so we can check if there is a renovation with the same name,
     *                     other than the renovation it is already associated with
     * @return a string containing the error message
     */
    public static String validateRenovationName(RenovationRepository renovationRepository, String renovationName, long renovationId) {
        List<String> errors = new ArrayList<>();

        if (renovationName == null || renovationName.trim().isEmpty())  {
            errors.add(RENOVATION_NAME_EMPTY_MESSAGE);
        } else if (!isNameValid(renovationName)) {
            errors.add(RENOVATION_NAME_INVALID_MESSAGE);
        } else if (renovationRepository.findByName(renovationName.trim().replaceAll("\s\s+", " "))
                .filter(r -> r.getId() != renovationId).isPresent()) {
            errors.add(RENOVATION_NAME_NOT_UNIQUE_MESSAGE);
        }
        return String.join("\n", errors);
    }
}
