package nz.ac.canterbury.seng302.homehelper.integration.repository.activity;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Task;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.model.activity.ActivityType;
import nz.ac.canterbury.seng302.homehelper.model.renovation.RenovationMemberRole;
import nz.ac.canterbury.seng302.homehelper.repository.activity.ActivityRepository;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.activity.ActivityService;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LiveUpdateRepositoryTests {

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    private User ownerUser;
    private User memberUser;
    private Renovation renovation;
    private Task privateTask;


    @BeforeEach
    void setup() {
        activityRepository.deleteAll();
        userRepository.deleteAll();
        renovationRepository.deleteAll();

        ownerUser = new User("John", "Terraria", "terrarian@gmail.com", "Abc123!!", "Abc123!!");
        ownerUser.setActivated(true);
        userRepository.save(ownerUser);

        memberUser = new User("Jane", "Infernum", "infernum@gmail.com", "Abc123!!", "Abc123!!");
        memberUser.setActivated(true);
        userRepository.save(memberUser);

        renovation = new Renovation("GetFixedBoi", "1.4.5 when?");
        privateTask = new Task(renovation, "1.4.5 update", "plz release", "");
        renovation.setOwner(ownerUser);
        renovation.addMember(memberUser, RenovationMemberRole.MEMBER);
        renovation.addTask(privateTask);
        renovationRepository.save(renovation);
    }

    @Test
    void ownerUserHasZeroActivities_searchForFiveActivitiesForOwner_returnEmptyList() {
        Pageable pageable = PageRequest.of(0, 5);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(0, results.size());
    }

    @Test
    void memberUserHasZeroActivities_searchForFiveActivitiesForMember_returnEmptyList() {
        Pageable pageable = PageRequest.of(0, 5);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(memberUser, pageable);
        assertEquals(0, results.size());
    }

    @Test
    void ownerUserHasOneActivity_searchForOneActivityForOwner_returnOneActivity() {
        Pageable pageable = PageRequest.of(0, 1);
        LiveUpdate update = new LiveUpdate(ownerUser, renovation, ActivityType.BUDGET_EDITED);
        activityRepository.save(update);

        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(1, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(ownerUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
            assertEquals(update, resultUpdate);
        }
    }

    @Test
    void memberUserHasOneActivity_searchForOneActivityForMember_returnOneActivity() {
        Pageable pageable = PageRequest.of(0, 1);
        LiveUpdate update = new LiveUpdate(memberUser, renovation, ActivityType.BUDGET_EDITED);
        activityRepository.save(update);

        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(memberUser, pageable);
        assertEquals(1, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(memberUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void userHasOneActivity_searchForNoActivities_returnEmptyList() {
        Pageable pageable = PageRequest.of(0, 0);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(0, results.size());
    }

    @Test
    void ownerUserHasFiveActivities_searchForFiveActivitiesForOwner_returnFiveActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                ownerUser);
        Pageable pageable = PageRequest.of(0, 5);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(5, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(ownerUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void memberUserHasFiveActivities_searchForFiveActivitiesForMember_returnFiveActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                memberUser);
        Pageable pageable = PageRequest.of(0, 5);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(memberUser, pageable);
        assertEquals(5, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(memberUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void ownerUserHasFiveActivities_searchForFourActivitiesForOwner_returnFourActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                ownerUser);
        Pageable pageable = PageRequest.of(0, 4);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(4, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(ownerUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void memberUserHasFiveActivities_searchForFourActivitiesForMember_returnFourActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                memberUser);
        Pageable pageable = PageRequest.of(0, 4);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(memberUser, pageable);
        assertEquals(4, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(memberUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void ownerUserHasFiveActivities_searchForSixActivitiesForOwner_returnFiveActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                ownerUser);
        Pageable pageable = PageRequest.of(0, 6);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(ownerUser, pageable);
        assertEquals(4, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(ownerUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    @Test
    void memberUserHasFiveActivities_searchForSixActivitiesForMember_returnFourActivitiesInOrder() {
        Instant now = Instant.now();
        createUpdates(5,
                i -> now.plus(i, ChronoUnit.MINUTES),
                memberUser);
        Pageable pageable = PageRequest.of(0, 6);
        List<LiveUpdate> results = activityRepository.findRecentActivityByUser(memberUser, pageable);
        assertEquals(4, results.size());

        for (LiveUpdate resultUpdate : results) {
            assertEquals(memberUser, resultUpdate.getUser());
            assertEquals(renovation, resultUpdate.getRenovation());
            assertEquals(ActivityType.BUDGET_EDITED, resultUpdate.getActivityType());
        }
    }

    /**
     * Helper method to create a lot of updates
     * @param count              num of updates to make
     * @param timestampSupplier  function to supply the timestamps
     * @param user               the user that the updates are made for
     * @return                   A list of saved updates
     */
    private List<LiveUpdate> createUpdates(int count, Function<Integer, Instant> timestampSupplier, User user) {
        List<LiveUpdate> list = IntStream.rangeClosed(0, count)
                .mapToObj(i -> {
                    LiveUpdate update = new LiveUpdate(user, renovation, ActivityType.BUDGET_EDITED);
                    update.setTimestamp(timestampSupplier.apply(i));
                    return update;
                }).toList();
        return Lists.newArrayList(activityRepository.saveAll(list));
    }
}
