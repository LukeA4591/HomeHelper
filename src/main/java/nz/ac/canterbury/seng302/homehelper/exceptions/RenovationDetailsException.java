package nz.ac.canterbury.seng302.homehelper.exceptions;

public class RenovationDetailsException extends Exception {

    private final String nameErrorMessage;
    private final String descriptionErrorMessage;

    private String streetError;
    private String suburbError;
    private String cityError;
    private String postcodeError;
    private String countryError;
    private String fieldError;

    public RenovationDetailsException(String nameErrorMessage, String descriptionErrorMessage) {
        this.nameErrorMessage = nameErrorMessage;
        this.descriptionErrorMessage = descriptionErrorMessage;
        this.streetError = "";
        this.suburbError = "";
        this.cityError = "";
        this.postcodeError = "";
        this.countryError = "";
        this.fieldError = "";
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
