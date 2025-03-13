package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Validation utility containing static methods to validate a renovations attributes and room names.
 */
public class RenovationValidation {
    /**
     * Adds error messages to a list of errors to validate if a room name is too long, empty, or contains
     * characters that are not a space or alphanumeric
     * @param roomName name of the room
     * @param renovation renovation that the room is being added to.
     */
    public static String validateRoomName(String roomName, Renovation renovation) {
        List<String> errors = new ArrayList<>();
        if (renovation.getRooms().stream().anyMatch(room -> room.getName().equalsIgnoreCase(roomName))) {
            errors.add("Renovation record room name is not unique");
        }
        if (roomName.isEmpty()) {
            errors.add("Renovation record room name cannot be empty");
        }
        if (!roomName.matches("^[a-zA-Z0-9 ]*$")) {
            errors.add("Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        }
        return String.join("\n", errors);
    }

    /**
     * Returns an error message if the renovation record description is not valid (too long)
     * @param renovationDescription the renovation description to be validated
     * @return a string containing the error message
     */
    public static String validateRenovationDescription(String renovationDescription) {
        List<String> errors = new ArrayList<>();
        if (renovationDescription.length() > 512 ) {
            errors.add("Renovation record description must be 512 characters or less");
        }
        return String.join("\n", errors );
    }


    /**
     * Returns an error message if the renovation record name is not valid (too long)
     * @param renovationName the renovation name to be validated
     * @param renovationId the id of the renovation to be validated so we can check if there is a renovation with the same name,
     *                     other than the renovation it is already associated with
     * @return a string containing the error message
     */
    public static String validateRenovationName(RenovationRepository renovationRepository, String renovationName, long renovationId) {
        List<String> errors = new ArrayList<>();

        if (renovationName == null || renovationName.trim().isEmpty())  {
            errors.add("Renovation record name cannot by empty");
        }
        else if (!renovationName.matches("^[a-zA-Z0-9 .'-]+$") ) {
            errors.add("Renovation record name must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        }
        else if (renovationRepository.findByName(renovationName.trim().replaceAll("\s\s+", " "))
                .filter(r -> r.getId() != renovationId).isPresent()) {
            errors.add("Renovation record name is not unique");
        }
        return String.join("\n", errors);
    }
}
