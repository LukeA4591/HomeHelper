package nz.ac.canterbury.seng302.homehelper.model.ai;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Room;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Task;

import java.util.List;

public record TaskAiView(
        String name,
        String description,
        String state,
        String dueDate,
        List<String> rooms,
        List<ExpenseAiView> expenses
) {
    public TaskAiView(Task task) {
        this(
                task.getName(),
                task.getDescription(),
                task.getState().name(),
                // due dates are optional
                task.getDueDate() == null ? null : task.getDueDate().toString(),
                task.getRooms().stream().map(Room::getName).toList(),
                task.getExpenses().stream().map(ExpenseAiView::new).toList()
        );
    }
}
