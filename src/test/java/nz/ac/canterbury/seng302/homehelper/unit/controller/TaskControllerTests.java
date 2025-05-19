package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.renovation.TaskController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.ui.Model;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TaskControllerTests {
    @Mock
    private RenovationService renovationService;
    @Mock
    private CalendarService calendarService;
    @Mock private Renovation renovation;
    @Mock private Task task;
    @Mock private Model model;
    @InjectMocks
    private TaskController taskController;
    @BeforeEach
    void setUp() {
        when(renovationService.getRenovation(1L)).thenReturn(Optional.of(renovation));
        when(renovationService.getTask(1L)).thenReturn(task);
    }
    @Test
    void userCameFromTaskTab_userClicksSubmitOnEditTaskPage_returnsToTaskTab(){
        String redirectUrl = taskController.submitEditTaskForm(1L,1L,"TestTask","This is a task",
                null, null, 1, "", "tasks", null, "NOT_STARTED", model);
        assertEquals("redirect:/myRenovations/1?page=1", redirectUrl
        );

    }
    @Test
    void userCameFromCalendarTab_userClicksSubmitOnEditTaskPage_returnsToCalendarTab(){
        String redirectUrl = taskController.submitEditTaskForm(1L,1L,"TestTask","This is a task",
                null, null, 1, "", "calendar", "2025-06-25", "NOT_STARTED", model);
        assertEquals("redirect:/myRenovations/1?tab=calendar&dateStr=2025-06-25", redirectUrl
        );
    }

}
