package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TagIntegrationTests {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TagService tagService;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    private Renovation renovation;

    @BeforeEach
    void setUpDatabase() {
        renovationRepository.deleteAll();
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        userRepository.save(user);
        renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setUser(user);
        renovationRepository.save(renovation);
    }

    @Test
    @Transactional
    public void addTag_Success_CorrectRenovation() throws TagException {
        tagService.save(new Tag("TestTag", renovation));
        List<Tag> savedTags = tagService.getByTag("TestTag");
        assertEquals(renovation, savedTags.get(0).getRenovation());
    }

    @Test
    @Transactional
    public void addTag_Success_CorrectText() throws TagException {
        tagService.save(new Tag("TestTag", renovation));
        List<Tag> savedTags = tagService.getByRenovationID(renovation.getId());
        assertEquals("TestTag", savedTags.get(0).getTag());
    }

    @Test
    @Transactional
    public void addTag_Failure_TooManyThrowsException() throws TagException {
        tagService.save(new Tag("TestOne", renovation));
        tagService.save(new Tag("TestTwo", renovation));
        tagService.save(new Tag("TestThree", renovation));
        tagService.save(new Tag("TestFour", renovation));
        tagService.save(new Tag("TestFive", renovation));
        assertEquals(5, renovation.getTags().size());
        assertThrows(TagException.class, () -> tagService.save(new Tag("TestSix", renovation)));
    }

    @Test
    @Transactional
    public void removeTag_Success_DeletedSingleTag() throws TagException {
        tagService.save(new Tag("TestTag", renovation));
        List<Tag> savedTags = tagService.getByTag("TestTag");
        assertEquals(renovation, savedTags.get(0).getRenovation());

        tagService.remove(savedTags.get(0));
        List<Tag> updatedTags = tagService.getByTag("TestTag");
        assertTrue(updatedTags.isEmpty());
    }

    @Test
    @Transactional
    public void removeTag_Success_CorrectResultSize() throws TagException {
        tagService.save(new Tag("TestOne", renovation));
        tagService.save(new Tag("TestTwo", renovation));
        tagService.save(new Tag("TestThree", renovation));
        List<Tag> savedTags = tagService.getByRenovationID(renovation.getId());
        assertEquals(3, savedTags.size());

        tagService.remove(savedTags.get(0));
        List<Tag> updatedTags = tagService.getByRenovationID(renovation.getId());
        assertEquals(2, updatedTags.size());
    }

    @Test
    @Transactional
    public void removeTag_Success_CorrectRemainingTags() throws TagException {
        tagService.save(new Tag("TestOne", renovation));
        tagService.save(new Tag("TestTwo", renovation));
        tagService.save(new Tag("TestThree", renovation));
        List<Tag> savedTags = tagService.getByRenovationID(renovation.getId());
        assertEquals(3, savedTags.size());

        tagService.remove(savedTags.get(0));
        List<Tag> updatedTags = tagService.getByRenovationID(renovation.getId());
        assertTrue(updatedTags.contains(savedTags.get(1)) && updatedTags.contains(savedTags.get(2)));
    }

}
