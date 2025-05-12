package nz.ac.canterbury.seng302.homehelper.exceptions;

/**
 * Location Validation Exception; something was wrong with user-submitted location details.
 */
public class LocationException extends RenovationDetailsException {

  private String streetError;
  private String suburbError;
  private String cityError;
  private String postcodeError;
  private String countryError;
  private String fieldError;


  /**
   * Constructor for Location validation exceptions
   */
  public LocationException(String nameErrorMessage, String descriptionErrorMessage) {
      super(nameErrorMessage, descriptionErrorMessage);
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
