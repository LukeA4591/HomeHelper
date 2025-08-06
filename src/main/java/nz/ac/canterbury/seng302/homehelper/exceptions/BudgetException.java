package nz.ac.canterbury.seng302.homehelper.exceptions;

import java.util.Map;

public class BudgetException extends RuntimeException {
    private final Map<String, String> fieldErrors;

    public BudgetException(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
