package nz.ac.canterbury.seng302.homehelper.exceptions;

public class RenovationDetailsException extends Exception {

    private final String nameErrorMessage;
    private final String descriptionErrorMessage;

    public RenovationDetailsException(String nameErrorMessage, String descriptionErrorMessage) {
        this.nameErrorMessage = nameErrorMessage;
        this.descriptionErrorMessage = descriptionErrorMessage;
    }

    /**
     * Gets the name of the error message
     *
     * @return the name of the error message
     */
    public String getNameErrorMessage() {
        return nameErrorMessage;
    }

    /**
     * Gets the description of the error message
     *
     * @return the description of the error message
     */
    public String getDescriptionErrorMessage() {
        return descriptionErrorMessage;
    }
}
