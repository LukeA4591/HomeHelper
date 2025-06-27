package nz.ac.canterbury.seng302.homehelper.utility;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import org.springframework.web.util.UriComponentsBuilder;

public class UriBuilder {
    private UriBuilder() {}

    public static UriComponentsBuilder fromRequest(AppConfig appConfig, HttpServletRequest request) {
        return UriComponentsBuilder
                .fromUriString(appConfig.getBaseUrl())
                .path(request.getRequestURI())
                .query(request.getQueryString());
    }
}
