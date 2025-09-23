package nz.ac.canterbury.seng302.homehelper.integration.controller.renovation.activity;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskControllerActivityTests {

    @MockBean
    private ActivityService activityService;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private MockMvc mockMvc;

    private User ownerUser;
    private User memberUser;
    private Renovation privateRenovation;
    private Renovation publicRenovation;
    private Task privateTask;
    private Task publicTask;

    private LiveUpdate ownerUpdate1;
    private LiveUpdate ownerUpdate2;
    private LiveUpdate ownerUpdate3;
    private LiveUpdate ownerUpdate4;
    private LiveUpdate ownerUpdate5;
    private LiveUpdate ownerUpdate6;

    private LiveUpdate memberUpdate1;
    private LiveUpdate memberUpdate2;
    private LiveUpdate memberUpdate3;
    private LiveUpdate memberUpdate4;
    private LiveUpdate memberUpdate5;
    private LiveUpdate memberUpdate6;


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

        privateRenovation = new Renovation("GetFixedBoi", "1.4.5 when?");
        privateTask = new Task(privateRenovation, "1.4.5 update", "plz release", "");
        privateRenovation.setOwner(ownerUser);
        privateRenovation.addMember(memberUser, RenovationMemberRole.MEMBER);
        privateRenovation.addTask(privateTask);
        renovationRepository.save(privateRenovation);

        publicRenovation = new Renovation("Infernum", "update when?");
        publicTask = new Task(publicRenovation, "Calamity update", "plz release", "");
        publicRenovation.setOwner(ownerUser);
        publicRenovation.addMember(memberUser, RenovationMemberRole.MEMBER);
        publicRenovation.addTask(publicTask);
        publicRenovation.setPublic(true);
        renovationRepository.save(publicRenovation);

        ownerUpdate1 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.BUDGET_EDITED);
        ownerUpdate2 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.INVITE_ACCEPTED);
        ownerUpdate3 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.INVITE_DECLINED);
        ownerUpdate4 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.EXPENSE_ADDED);
        ownerUpdate5 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.TASK_ADDED);
        ownerUpdate6 = new LiveUpdate(ownerUser, privateRenovation, ActivityType.TASK_CHANGED_FROM_NOT_STARTED);

        activityService.saveLiveUpdate(ownerUpdate1);
        activityService.saveLiveUpdate(ownerUpdate2);
        activityService.saveLiveUpdate(ownerUpdate3);
        activityService.saveLiveUpdate(ownerUpdate4);
        activityService.saveLiveUpdate(ownerUpdate5);
        activityService.saveLiveUpdate(ownerUpdate6);

        memberUpdate1 = new LiveUpdate(memberUser, privateRenovation, ActivityType.BUDGET_EDITED);
        memberUpdate2 = new LiveUpdate(memberUser, privateRenovation, ActivityType.INVITE_ACCEPTED);
        memberUpdate3 = new LiveUpdate(memberUser, privateRenovation, ActivityType.INVITE_DECLINED);
        memberUpdate4 = new LiveUpdate(memberUser, privateRenovation, ActivityType.EXPENSE_ADDED);
        memberUpdate5 = new LiveUpdate(memberUser, privateRenovation, ActivityType.TASK_ADDED);
        memberUpdate6 = new LiveUpdate(memberUser, privateRenovation, ActivityType.TASK_CHANGED_FROM_NOT_STARTED);

        activityService.saveLiveUpdate(memberUpdate1);
        activityService.saveLiveUpdate(memberUpdate2);
        activityService.saveLiveUpdate(memberUpdate3);
        activityService.saveLiveUpdate(memberUpdate4);
        activityService.saveLiveUpdate(memberUpdate5);
        activityService.saveLiveUpdate(memberUpdate6);
    }

    @Test
    void privateRenovation_ownerCreatingTask_savesTaskAddedActivity() throws Exception {
        mockMvc.perform(post("/myRenovations/{id}/newTask", privateRenovation.getId())
                        .with(csrf())
                        .with(user(String.valueOf(ownerUser.getId())).password(ownerUser.getPassword()).roles("USER"))
                        .param("taskName", "New Task")
                        .param("taskDescription", "plz release")
                        .param("state", "NOT_STARTED")
                        .param("dateInvalid", ""))
                .andExpect(status().is3xxRedirection());

        verify(activityService, times(1)).saveLiveUpdate(any());
        verify(activityService, times(1)).sendUpdate(any());

        ArgumentCaptor<LiveUpdate> captor = ArgumentCaptor.forClass(LiveUpdate.class);
        verify(activityService, times(1)).saveLiveUpdate(captor.capture());
    }


}

