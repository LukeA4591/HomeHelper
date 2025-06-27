package nz.ac.canterbury.seng302.homehelper.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Component that provides access to the application's base URL as defined
 * in the application properties.
 */
@Component
public class AppConfig {

    /**
     * The base URL of the application injected from the app.base-url property
     * defined in the application properties.
     */
    @Value("${app.full-base-url}")
    private String fullBaseUrl;

    @Value("${app.base-url}")
    private String baseUrl;

    public String getFullBaseUrl() {
        return fullBaseUrl;
    }

    /**
     * Returns the applications base URL as defined in the configuration.
     *
     * @return the configured base URL.
     */
    public String getBaseUrl() {
        return baseUrl;
    }
}
