package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.TaskState;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
@ExtendWith(MockitoExtension.class)
public class TaskServiceIntegrationTests {

    @Autowired
    private TaskService taskService;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void countUncompletedTasksByRenovationId_noTasks_returnsZero() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        assertEquals(0, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }

    @Test
    void countUncompletedTasksByRenovationId_onlyCancelledAndCompletedTasks_returnsZero() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        Task task1 = new Task(renovation, "Cancelled Task", "Description", "icon.png");
        task1.setState(TaskState.CANCELLED);
        renovation.addTask(task1);

        Task task2 = new Task(renovation, "Completed Task", "Description", "icon.png");
        task2.setState(TaskState.COMPLETED);
        renovation.addTask(task2);

        renovationRepository.save(renovation);

        assertEquals(0, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }

    @Test
    void countUncompletedTasksByRenovationId_NotStartedTask_returnsOne() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        Task task1 = new Task(renovation, "Not Started Task", "Description", "icon.png");
        task1.setState(TaskState.NOT_STARTED);
        renovation.addTask(task1);
        renovationRepository.save(renovation);

        assertEquals(1, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }

    @Test
    void countUncompletedTasksByRenovationId_InProgressTask_returnsOne() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        Task task1 = new Task(renovation, "In Progress Task", "Description", "icon.png");
        task1.setState(TaskState.IN_PROGRESS);
        renovation.addTask(task1);
        renovationRepository.save(renovation);

        assertEquals(1, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }

    @Test
    void countUncompletedTasksByRenovationId_BlockedTask_returnsOne() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        Task task1 = new Task(renovation, "Blocked Task", "Description", "icon.png");
        task1.setState(TaskState.BLOCKED);
        renovation.addTask(task1);
        renovationRepository.save(renovation);

        assertEquals(1, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }

    @Test
    void countUncompletedTasksByRenovationId_CombinationOfTasks_returnsThree() {
        User user = new User("Susan", "Susanson", "susan@gmail.com", "password", "password");
        userRepository.save(user);

        Renovation renovation = new Renovation("Reno", "");
        renovation.setOwner(user);
        renovationRepository.save(renovation);

        Task task1 = new Task(renovation, "Cancelled Task", "Description", "icon.png");
        task1.setState(TaskState.CANCELLED);
        renovation.addTask(task1);

        Task task2 = new Task(renovation, "Completed Task", "Description", "icon.png");
        task2.setState(TaskState.COMPLETED);
        renovation.addTask(task2);

        Task task3 = new Task(renovation, "Not Started Task", "Description", "icon.png");
        task3.setState(TaskState.NOT_STARTED);
        renovation.addTask(task3);

        Task task4 = new Task(renovation, "In Progress Task", "Description", "icon.png");
        task4.setState(TaskState.IN_PROGRESS);
        renovation.addTask(task4);

        Task task5 = new Task(renovation, "Blocked Task", "Description", "icon.png");
        task5.setState(TaskState.BLOCKED);
        renovation.addTask(task5);

        renovationRepository.save(renovation);

        assertEquals(3, taskService.countUncompletedTasksByRenovationId(renovation.getId()));
    }
}
