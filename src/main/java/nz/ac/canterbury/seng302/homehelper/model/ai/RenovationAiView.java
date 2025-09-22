package nz.ac.canterbury.seng302.homehelper.model.ai;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Room;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Tag;

import java.util.List;

public record RenovationAiView(
        String name,
        String description,
        String ownerFullName,
        List<String> tags,
        List<String> rooms,
        List<TaskAiView> tasks,
        BudgetAiView budget
) {
    public RenovationAiView(Renovation renovation) {
        this(
                renovation.getName(),
                renovation.getDescription(),
                renovation.getOwner().getFullName(),
                renovation.getTags().stream().map(Tag::getTag).toList(),
                renovation.getRooms().stream().map(Room::getName).toList(),
                renovation.getTasks().stream().map(TaskAiView::new).toList(),
                new BudgetAiView(renovation.getBudget())
        );
    }
}
