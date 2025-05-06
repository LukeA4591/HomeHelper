package nz.ac.canterbury.seng302.homehelper.integration;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
public class TagAutocompleteIntegrationTests {

    @Autowired
    private TagService tagService;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUpDatabase() throws Exception {
        renovationRepository.deleteAll();
        userRepository.deleteAll();

        String plaintextPassword = "Password123!";
        String encryptedPassword = (passwordEncoder.encode(plaintextPassword));
        User user = new User("Test", "user", "user@test.com", encryptedPassword, encryptedPassword);
        user.setActivated(true);
        userRepository.save(user);

        Renovation renovationOne = new Renovation("Kitchen", "Floor Walls Island");
        renovationOne.setUser(user);
        renovationRepository.save(renovationOne);

        Renovation renovationTwo = new Renovation("Bedroom", "Ceiling Walls");
        renovationTwo.setUser(user);
        renovationRepository.save(renovationTwo);

        Renovation renovationThree = new Renovation("Bathroom", "Tiles Floor Walls");
        renovationThree.setUser(user);
        renovationRepository.save(renovationThree);

        tagService.save(new Tag("New", renovationOne));
        tagService.save(new Tag("Fix", renovationOne));
        tagService.save(new Tag("Table", renovationOne));

        tagService.save(new Tag("New", renovationTwo));
        tagService.save(new Tag("Fix", renovationTwo));
        tagService.save(new Tag("Ceiling", renovationTwo));

        tagService.save(new Tag("Old", renovationThree));
        tagService.save(new Tag("Fix", renovationThree));
        tagService.save(new Tag("Flooring", renovationThree));
    }
    // For later use:
    // .with(csrf())
    // .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))

    @Test
    public void userHasMultipleRenovationsWithTags_userSearchesForExactTag_returnCorrespondingTag() {

    }

    @Test
    public void userHasMultipleRenovationsWithTags_userSearchesForPartialTag_returnTagsThatMatch() {

    }

    @Test
    public void userHasMultipleRenovationsWithTags_userSelectsTagAndSearchesIt_returnRenovationsWithRelevantTag() {

    }

    @Test
    public void userHasMultipleRenovationsWithTags_userLooksForTagThatDoesntExist_showNoMatchesMessage() {

    }

    @Test
    public void userLooksForTagThatDoesntExist_userAddsTag_tagIsAddedToRenovation() {

    }


}
