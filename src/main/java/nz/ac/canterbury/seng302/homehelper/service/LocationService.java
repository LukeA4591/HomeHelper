package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.exceptions.LocationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static nz.ac.canterbury.seng302.homehelper.validation.LocationValidation.*;

/**
 * Location service class
 */
@Service
public class LocationService {

    /**
     * Constructor
     */
    public LocationService() {
    }

    /**
     * Run validation for user-submitted location details.
     * Throws LocationException if any checks fail.
     * @param location                 User-submitted location data
     * @return                         True if validated successfully
     * @throws LocationException       Error validating user data; contains relevant error messages
     */
    public boolean validateLocation(Location location, String nameErrorMessage, String descriptionErrorMessage) throws RenovationDetailsException {

        RenovationDetailsException locationException = new RenovationDetailsException(nameErrorMessage, descriptionErrorMessage);
        boolean valid = true;

        // Check all required fields were provided
        if (!validateRequiredFields(location)) {
            locationException.setFieldError("One or more required fields are missing.");
            valid = false;
        }

        // Check contents of each field:

        String streetResult = validateStreet(location.getStreetAddress());
        if (!streetResult.isEmpty()) {
            locationException.setStreetError(streetResult);
            valid = false;
        }

        String suburbResult = validateSuburb(location.getSuburb());
        if (!suburbResult.isEmpty()) {
            locationException.setSuburbError(suburbResult);
            valid = false;
        }

        String cityResult = validateCity(location.getCity());
        if (!cityResult.isEmpty()) {
            locationException.setCityError(cityResult);
            valid = false;
        }

        String postcodeResult = validatePostcode(location.getPostcode());
        if (!postcodeResult.isEmpty()) {
            locationException.setPostcodeError(postcodeResult);
            valid = false;
        }

        String countryResult = validateCountry(location.getCountry());
        if (!countryResult.isEmpty()) {
            locationException.setCountryError(countryResult);
            valid = false;
        }

        if (!valid) {
            // Problems validating user's data
            throw locationException;
        }

        // User's data was validated successfully
        return valid;
    }

}
