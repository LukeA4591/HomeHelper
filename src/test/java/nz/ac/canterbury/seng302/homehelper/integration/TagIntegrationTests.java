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
        User secondUser = new User("Another", "user", "anotherUser@test.com", "Password123!", "Password123!");
        userRepository.save(secondUser);
    }

    @Test
    @Transactional
    public void addTag_Success() throws TagException {
        tagService.save(new Tag("TestTag", renovation));
        List<Tag> savedTags = tagService.getByTag("TestTag");
        assertTrue(savedTags.get(0).getRenovation().equals(renovation));
    }

    @Test
    @Transactional
    public void addTooManyTags_Failure() throws TagException {
        Tag tag = new Tag("TestOne", renovation);
        tagService.save(tag);
        Tag tag2 = new Tag("TestTwo", renovation);
        tagService.save(tag2);
        Tag tag3 = new Tag("TestThree", renovation);
        tagService.save(tag3);
        Tag tag4 = new Tag("TestFour", renovation);
        tagService.save(tag4);
        Tag tag5 = new Tag("TestFive", renovation);
        tagService.save(tag5);
        //assertEquals(5, renovation.getTags().size());
        Tag tag6 = new Tag("TestSix", renovation);
        assertThrows(TagException.class, () -> tagService.save(tag6));
    }

}
