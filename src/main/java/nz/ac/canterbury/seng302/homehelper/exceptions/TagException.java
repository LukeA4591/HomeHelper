package nz.ac.canterbury.seng302.homehelper.exceptions;

public class TagException extends Exception {

  private final String message;

  public TagException(String message) {
    this.message = message;
  }
  public String getMessage() {
    return message;
  }

}
