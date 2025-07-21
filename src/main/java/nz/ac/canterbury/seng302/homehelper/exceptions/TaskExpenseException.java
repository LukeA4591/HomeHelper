package nz.ac.canterbury.seng302.homehelper.exceptions;

public class TaskExpenseException extends RuntimeException {

    private final String nameErrorMessage;
    private final String expenseErrorMessage;
    private final String dateErrorMessage;

    public TaskExpenseException(String nameErrorMessage, String expenseErrorMessage, String dateErrorMessage) {
        this.nameErrorMessage = nameErrorMessage;
        this.expenseErrorMessage = expenseErrorMessage;
        this.dateErrorMessage = dateErrorMessage;
    }

    public String getNameErrorMessage() { return nameErrorMessage; }

    public String getExpenseErrorMessage() { return expenseErrorMessage; }

    public String getDateErrorMessage() { return dateErrorMessage; }
}
