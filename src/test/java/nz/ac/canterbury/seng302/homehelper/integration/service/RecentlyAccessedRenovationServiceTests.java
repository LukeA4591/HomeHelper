package nz.ac.canterbury.seng302.homehelper.integration.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RecentlyAccessedRenovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RecentlyAccessedRenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RecentlyAccessedRenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    @Test
    void ownerHasNotAccessedPrivateRenovationBefore_ownerAccessesPrivateRenovation_accessEntryLoggedForOwner() {
        assertEquals(Optional.empty(), recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, ownerUser));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(privateRenovation, ownerUser);
        LocalDateTime afterTime = LocalDateTime.now();
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, ownerUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void memberHasNotAccessedPrivateRenovationBefore_memberAccessesPrivateRenovation_accessEntryLoggedForMember() {
        assertEquals(Optional.empty(), recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, memberUser));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(privateRenovation, memberUser);
        LocalDateTime afterTime = LocalDateTime.now();
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, memberUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void ownerHasNotAccessedPublicRenovationBefore_ownerAccessesPublicRenovation_accessEntryLoggedForOwner() {
        assertEquals(Optional.empty(), recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, ownerUser));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(publicRenovation, ownerUser);
        LocalDateTime afterTime = LocalDateTime.now();
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, ownerUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void memberHasNotAccessedPublicRenovationBefore_memberAccessesPublicRenovation_accessEntryLoggedForMember() {
        assertEquals(Optional.empty(), recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, memberUser));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(publicRenovation, memberUser);
        LocalDateTime afterTime = LocalDateTime.now();
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, memberUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void nonMemberHasNotAccessedPublicRenovationBefore_nonMemberAccessesPublicRenovation_accessEntryLoggedForNonMember() {
        assertEquals(Optional.empty(), recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, nonMemberUser));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(publicRenovation, nonMemberUser);
        LocalDateTime afterTime = LocalDateTime.now();
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(publicRenovation, nonMemberUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void ownerHasAccessedPrivateRenovationBefore_ownerAccessesPrivateRenovation_accessEntryUpdatedForOwner() {
        RecentlyAccessedRenovation recentlyAccessedRenovation = new RecentlyAccessedRenovation(ownerUser, privateRenovation);
        recentlyAccessedRenovation.setTimeAccessed(LocalDateTime.of(2025, 9, 17, 15, 30, 0));
        recentlyAccessedRenovationRepository.save(recentlyAccessedRenovation);
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, ownerUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertTrue(rar.getTimeAccessed().isBefore(LocalDateTime.now()));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(privateRenovation, ownerUser);
        LocalDateTime afterTime = LocalDateTime.now();
        rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, ownerUser);
        assertTrue(rarOpt.isPresent());
        rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }

    @Test
    void memberHasAccessedPrivateRenovationBefore_memberAccessesPrivateRenovation_accessEntryUpdatedForMember() {
        RecentlyAccessedRenovation recentlyAccessedRenovation = new RecentlyAccessedRenovation(memberUser, privateRenovation);
        recentlyAccessedRenovation.setTimeAccessed(LocalDateTime.of(2025, 9, 17, 15, 30, 0));
        recentlyAccessedRenovationRepository.save(recentlyAccessedRenovation);
        Optional<RecentlyAccessedRenovation> rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, memberUser);
        assertTrue(rarOpt.isPresent());
        RecentlyAccessedRenovation rar = rarOpt.get();
        assertTrue(rar.getTimeAccessed().isBefore(LocalDateTime.now()));
        LocalDateTime beforeTime = LocalDateTime.now();
        recentlyAccessedRenovationService.createOrUpdateRecentlyAccessedRenovation(privateRenovation, memberUser);
        LocalDateTime afterTime = LocalDateTime.now();
        rarOpt = recentlyAccessedRenovationRepository.findByRenovationAndUser(privateRenovation, memberUser);
        assertTrue(rarOpt.isPresent());
        rar = rarOpt.get();
        assertFalse(rar.getTimeAccessed().isBefore(beforeTime));
        assertFalse(rar.getTimeAccessed().isAfter(afterTime));
    }
}
