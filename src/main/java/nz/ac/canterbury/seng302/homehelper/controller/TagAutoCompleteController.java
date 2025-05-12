package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/**
 * Controller for autocompleting tags
 */
// NOTE: When merging into dev, ensure that this functionality is moved into the controller from the tag-dynamic-search branch or vice versa
@RestController
public class TagAutoCompleteController {

    private static final Logger logger = LoggerFactory.getLogger(TagAutoCompleteController.class);
    private final TagService tagService;

    @Autowired
    public TagAutoCompleteController(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * Gets a list of autocompleted suggestions when the user searches for a tag
     * @param searchTerm the search input from the user
     * @param request the request sent by the browser to get the authenticated user from
     * @return a list of the tag names which is used by the frontend
     */
    @GetMapping("/tagAutoComplete")
    public List<String> tagAutoComplete(@RequestParam("term") String searchTerm, HttpServletRequest request) {
        logger.info("tagAutoComplete called with term: {}", searchTerm);
        Principal userPrincipal = request.getUserPrincipal();
        long userId = Long.parseLong(userPrincipal.getName());
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return List.of();
        }
        return tagService.getDistinctTagsBySearchTerm(searchTerm, userId);
    }


}

