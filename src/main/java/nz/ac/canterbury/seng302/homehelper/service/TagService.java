package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service class for Tags; currently unused(?) but keeping for future proofing
 */
@Service
public class TagService {

    public final TagRepository tagRepository;
    private final RenovationService renovationService;
    private final RenovationRepository renovationRepository;

    /**
     * Constructor; requires a TagRepository
     * @param tagRepository     Tag Repository accessor
     */
    @Autowired
    public TagService(TagRepository tagRepository, RenovationService renovationService, RenovationRepository renovationRepository) {
        this.tagRepository = tagRepository;
        this.renovationService = renovationService;
        this.renovationRepository = renovationRepository;
    }

    /**
     * Find tags that match the supplied renovation ID
     * @param id        ID of renovation
     * @return          List of matching tags
     */
    public List<Tag> getByRenovationID (long id) {
        return tagRepository.findByRenovation(id);
    }

    /**
     * Find renovations that match the supplied tag text
     * @param tag       Tag text string
     * @return          List of matching renovations
     */
    public List<Tag> getByTag (String tag) {
        return tagRepository.findByTag(tag);
    }

    /**
     * Save new tag to the database
     * @param newTag            Tag object to save
     * @throws TagException     Exception thrown if tag cannot be saved
     */
    public void save (Tag newTag) throws TagException {
        if (newTag.getRenovation().getTags().size() >= 5) {
            throw new TagException("Renovations can't have more than 5 tags.");
        }
        // Do other error checking
        Renovation reno = newTag.getRenovation();
        if (reno != null && !reno.getTags().contains(newTag)) {
            reno.addTag(newTag);
            renovationRepository.save(reno);
        }
    }

    public void remove (Tag tag) {
        Renovation reno = tag.getRenovation();
        if (reno != null && reno.getTags().contains(tag)) {
            reno.getTags().remove(tag);
            renovationRepository.save(reno);
        }
    }
}
