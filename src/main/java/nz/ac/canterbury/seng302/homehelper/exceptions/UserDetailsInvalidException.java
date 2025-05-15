package nz.ac.canterbury.seng302.homehelper.exceptions;

/**
 * Exception to be thrown when user details are invalid on registering, signing in or updating
 * user details
 */
public class UserDetailsInvalidException extends IllegalArgumentException {
    private String firstNameError;
    private String lastNameError;
    private String emailError;
    private String passwordError;

    private String streetError;
    private String suburbError;
    private String cityError;
    private String postcodeError;
    private String countryError;
    private String fieldError;


    public UserDetailsInvalidException() {
        this.firstNameError = "";
        this.lastNameError = "";
        this.emailError = "";
        this.passwordError = "";
        this.streetError = "";
        this.suburbError = "";
        this.cityError = "";
        this.postcodeError = "";
        this.countryError = "";
        this.fieldError = "";
    }

    public String getFirstNameError() {
        return firstNameError;
    }

    public void setFirstNameError(String firstNameError) {
        this.firstNameError = firstNameError;
    }

    public String getLastNameError() {
        return lastNameError;
    }

    public void setLastNameError(String lastNameError) {
        this.lastNameError = lastNameError;
    }

    public String getEmailError() {
        return emailError;
    }

    public void setEmailError(String emailError) {
        this.emailError = emailError;
    }

    public String getPasswordError() {
        return passwordError;
    }

    public void setPasswordError(String passwordError) {
        this.passwordError = passwordError;
    }

    // Getters and Setters:

    public String getStreetError() { return streetError; }
    public void setStreetError(String streetError) { this.streetError = streetError; }

    public String getSuburbError() { return suburbError; }
    public void setSuburbError(String suburbError) { this.suburbError = suburbError; }

    public String getCityError() { return cityError; }
    public void setCityError(String cityError) { this.cityError = cityError; }

    public String getPostcodeError() { return postcodeError; }
    public void setPostcodeError(String postcodeError) { this.postcodeError = postcodeError; }

    public String getCountryError() { return countryError; }
    public void setCountryError(String countryError) { this.countryError = countryError; }

    public String getFieldError() { return fieldError; }
    public void setFieldError(String fieldError) { this.fieldError = fieldError; }
}
