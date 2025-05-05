package nz.ac.canterbury.seng302.homehelper.controller.auth;

import nz.ac.canterbury.seng302.homehelper.service.MapboxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * Controller to handle requests to Map Box for location autocomplete
 *
 * Code modified from chat gpt
 */
@RestController
public class MapboxController {

    private final MapboxService mapboxService;

    @Autowired
    public MapboxController(MapboxService mapboxService) {
        this.mapboxService = mapboxService;
    }

    /**
     * Get mapping to autocomplete end point which returns json of the matching locations
     * to be displayed
     *
     * @param query string to query the MapBox API with
     * @return
     */
    @GetMapping("/autocomplete")
    public Mono<String> autocomplete(@RequestParam String query) {
        return mapboxService.autocomplete(query);
    }
}
