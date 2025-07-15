package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private Expense expense;

    @BeforeEach
    void setUp() {
        task = new Task(null, "Test Task", "Description", "icon.png");
        task.setId(1L);

        expense = new Expense(task, "Test Expense", 100L);
        expense.setId(2L);
        expense.setExpenseDate(LocalDate.of(2026, 1, 1));
    }

    @Test
    void findExpenseById_existingId_returnsExpense() {
        when(expenseRepository.findById(2L)).thenReturn(Optional.of(expense));

        Optional<Expense> result = taskService.findExpenseById(2L);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expense);
        verify(expenseRepository).findById(2L);
    }

    @Test
    void findExpenseById_nonExistingId_returnsEmpty() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Expense> result = taskService.findExpenseById(99L);

        assertThat(result).isNotPresent();
        verify(expenseRepository).findById(99L);
    }

    @Test
    void findExpenseByNameAndTask_matching_returnsList() {
        when(expenseRepository.findByNameAndTask("test expense", 1L))
                .thenReturn(Collections.singletonList(expense));

        List<Expense> results = taskService.findExpenseByNameAndTask("test expense", 1L);

        assertThat(results).containsExactly(expense);
        verify(expenseRepository).findByNameAndTask("test expense", 1L);
    }

    @Test
    void saveExpenseToTask_validIds_savesExpense() {
        when(taskRepository.findTaskById(1L)).thenReturn(Optional.of(task));
        when(expenseRepository.findById(2L)).thenReturn(Optional.of(expense));

        taskService.saveExpenseToTask(2L, 2L);

        assertThat(task.getExpenses()).contains(expense);
        verify(expenseRepository).save(expense);
    }

    @Test
    void saveExpenseToTask_invalidTask_throws() {
        when(taskRepository.findTaskById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.saveExpenseToTask(10L, 99L));
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void removeExpenseFromTask_validIds_deletesExpense() {
        task.addExpense(expense);
        when(taskRepository.findTaskById(1L)).thenReturn(Optional.of(task));
        when(expenseRepository.findById(2L)).thenReturn(Optional.of(expense));

        taskService.removeExpenseFromTask(2L, 1L);

        assertThat(task.getExpenses()).doesNotContain(expense);
        verify(expenseRepository).delete(expense);
    }

    @Test
    void removeExpenseFromTask_invalidExpense_throws() {
        when(taskRepository.findTaskById(1L)).thenReturn(Optional.of(task));
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.removeExpenseFromTask(99L, 1L));
        verify(expenseRepository, never()).delete(any());
    }
}

