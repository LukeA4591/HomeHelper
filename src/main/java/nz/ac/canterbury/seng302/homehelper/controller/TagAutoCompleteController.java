package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller that handles tag auto-completion requests.
 * Provides an endpoint to return a list of tag suggestions based on user input.
 */
@RestController
public class TagAutoCompleteController {

    Logger logger = LoggerFactory.getLogger(TagAutoCompleteController.class);
    private final TagService tagService;

    /**
     * Constructs a TagAutoCompleteController with the given TagService.
     *
     * @param tagService the TagService used to perform tag searches
     */
    @Autowired
    public TagAutoCompleteController(TagService tagService) { this.tagService = tagService; }

    /**
     * Endpoint for fetching tag suggestions based on a partial input string.
     *
     * @param tag the partial tag input entered by the user
     * @return a list of suggested tag strings matching the input
     */
    @GetMapping("/tagAutoComplete")
    public List<String> tagAutoComplete(@RequestParam() String tag) {
        return tagService.search(tag);
    }
}
