package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


// NOTE: When merging into dev, ensure that this functionality is moved into the controller from the tag-dynamic-search branch
@RestController
public class TagAutoCompleteController {

    private static final Logger logger = LoggerFactory.getLogger(TagAutoCompleteController.class);
    private final TagService tagService;

    @Autowired
    public TagAutoCompleteController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tagAutoComplete")
    public List<String> tagAutoComplete(@RequestParam("term") String term) {
        logger.info("tagAutoComplete called with term: {}", term);
        if (term == null || term.trim().isEmpty()) {
            return List.of();
        }
        return tagService.getDistinctTagsBySearchTerm(term);
    }
}

