package nz.ac.canterbury.seng302.homehelper.integration.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RecentlyAccessedRenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RecentlyAccessedRenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
@ExtendWith(MockitoExtension.class)
public class RecentlyAccessedRenovationServiceTests {

    @Autowired
    private RecentlyAccessedRenovationService recentlyAccessedRenovationService;

    @Autowired
    private RecentlyAccessedRenovationRepository recentlyAccessedRenovationRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    private Renovation privateRenovation;

    private Renovation publicRenovation;

    private User ownerUser;

    private User memberUser;

    private User nonMemberUser;

    @BeforeEach
    void setUp() {
        recentlyAccessedRenovationRepository.deleteAll();
        renovationRepository.deleteAll();
        userRepository.deleteAll();

        ownerUser = new User("Steve","Minecraft","steve.minecraft@gmail.com", "Abc123!!", "Abc123!!");
        ownerUser.setId(1L);
        ownerUser.setActivated(true);
        userRepository.save(ownerUser);

        memberUser = new User("Alex", "Minecraft", "alex.minecraft@gmail.com", "Abc123!!", "Abc123!!");
        memberUser.setId(2L);
        memberUser.setActivated(true);

        nonMemberUser = new User("Villager", "Minecraft", "villager@gmail.com", "Abc123!!", "Abc123!!");
        nonMemberUser.setId(3L);
        nonMemberUser.setActivated(true);
        userRepository.save(nonMemberUser);

        privateRenovation = new Renovation("Minecraft Dirt Hut", "3x4x3 dirt shack, first night");
        privateRenovation.setId(1L);
        privateRenovation.setOwner(ownerUser);
        renovationRepository.save(privateRenovation);

        publicRenovation = new Renovation("Woodland Mansion", "x=3400, y=70, z=-10023");
        publicRenovation.setId(2L);
        publicRenovation.setOwner(ownerUser);
        publicRenovation.setPublic(true);
        renovationRepository.save(publicRenovation);

        memberUser.addRenovation(privateRenovation);
        memberUser.addRenovation(publicRenovation);
        userRepository.save(memberUser);
    }
}
