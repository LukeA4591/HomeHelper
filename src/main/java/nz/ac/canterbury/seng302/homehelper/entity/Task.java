package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class representing a task object.
 */
@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 600)
    private String description;

    @Column
    private LocalDate due_date;

    @ManyToOne
    @JoinColumn(name = "renovation_id", nullable = false)
    private Renovation renovation;

    @ManyToMany
    @JoinTable(
            name="task_room",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id"))
    private List<Room> rooms;

    /**
     * JPA required no-args constructor
     */
    protected Task() {}

    /**
     * Creates a new Task object
     * @param renovation The renovation this task belongs to.
     * @param name The name of the task
     * @param description The description of the task
     */
    public Task(Renovation renovation, String name, String description) {
        this.renovation = renovation;
        this.name = name;
        this.description = description;
    }

    /**
     * Gets the ID of the task.
     * @return The task ID.
     */
    public long getId() {return id;}

    /**
     * Gets the name of the task.
     * @return The name of the task.
     */
    public String getName() {return name;}

    /**
     * Gets the description of the task
     * @return The description of the task
     */
    public String getDescription() {return description;}

    /**
     * Gets the due date of the task
     * @return The due date of the task
     */
    public LocalDate getDueDate() {return due_date;}

    /**
     * Gets the renovation that this task is for.
     * @return The renovation
     */
    public Renovation getRenovation() {return renovation;}

    /**
     * Sets the renovation that this task is for.
     * @param renovation The renovation the task is for
     */
    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
        if (renovation != null && !renovation.getTasks().contains(this)) {
            renovation.addTask(this);
        }
    }

    /**
     * Gets the list of rooms for this task
     * @return the list of rooms
     */
    public List<Room> getRooms() {return rooms;}

    /**
     * Adds a new room to this task
     * @param room the room to add
     */
    public void addRoom(Room room) {
        if (rooms == null) {
            rooms = new ArrayList<>();
        }
        if (!rooms.contains(room)) {
            rooms.add(room);
        }
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", due date='" + due_date + '\'' +
                ", renovation=" + renovation.getId() + '}';
    }

    public void setDueDate(LocalDate dueDate) {
        this.due_date = dueDate;
    }
}
