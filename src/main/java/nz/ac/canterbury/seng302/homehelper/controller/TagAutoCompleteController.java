package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TagAutoCompleteController {

    Logger logger = LoggerFactory.getLogger(TagAutoCompleteController.class);
    private final TagService tagService;

    @Autowired
    public TagAutoCompleteController(TagService tagService) { this.tagService = tagService; }

    @GetMapping("/tagAutoComplete")
    public List<String> tagAutoComplete(@RequestParam() String tag) {
        logger.info("tagAutoComplete called");
        return tagService.search(tag);
    }
}
