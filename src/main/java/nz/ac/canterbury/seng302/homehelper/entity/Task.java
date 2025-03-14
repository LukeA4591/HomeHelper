package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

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

    @ManyToOne
    @JoinColumn(name = "renovation_id", nullable = false)
    private Renovation renovation;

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
     * Gets the renovation that this task is for.
     * @return The renovation
     */
    public Renovation getRenovation() {return renovation;}

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", renovation=" + renovation.getId() + '}';
    }
}
