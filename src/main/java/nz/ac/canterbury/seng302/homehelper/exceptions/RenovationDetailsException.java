package nz.ac.canterbury.seng302.homehelper.exceptions;

public class RenovationDetailsException extends Exception {

    private final String nameErrorMessage;
    private final String descriptionErrorMessage;

    public RenovationDetailsException(String nameErrorMessage, String descriptionErrorMessage) {
        this.nameErrorMessage = nameErrorMessage;
        this.descriptionErrorMessage = descriptionErrorMessage;
    }

    public String getNameErrorMessage() {
        return nameErrorMessage;
    }

    public String getDescriptionErrorMessage() {
        return descriptionErrorMessage;
    }
}
