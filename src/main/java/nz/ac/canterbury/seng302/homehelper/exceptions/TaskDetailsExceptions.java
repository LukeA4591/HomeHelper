package nz.ac.canterbury.seng302.homehelper.exceptions;

public class TaskDetailsExceptions extends RuntimeException {
    private final String nameErrorMessage;
    private final String descriptionErrorMessage;
    private final String dueDateErrorMessage;

    public TaskDetailsExceptions(String nameErrorMessage, String descriptionErrorMessage, String dueDateErrorMessage) {
        this.nameErrorMessage = nameErrorMessage;
        this.descriptionErrorMessage = descriptionErrorMessage;
        this.dueDateErrorMessage = dueDateErrorMessage;
    }

    public String getNameErrorMessage() {
        return nameErrorMessage;
    }

    public String getDescriptionErrorMessage() {
        return descriptionErrorMessage;
    }
    public String getDueDateErrorMessage() {
        return dueDateErrorMessage;
    }
}
