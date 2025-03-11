package nz.ac.canterbury.seng302.homehelper.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

/**
 * Entity class representing a room object.
 */
@Entity
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "renovation_id", nullable = false)
    private Renovation renovation;

    /**
     * JPA required no-args constructor
     */
    protected Room() {}

    /**
     * Creates a new Room object.
     * @param renovation The renovation this room belongs to.
     * @param name The name of the room.
     */
    public Room(Renovation renovation, String name) {
        this.renovation = renovation;
        this.name = name;
    }

    /**
     * Gets the ID of the room.
     * @return The room ID.
     */
    public long getId() {
        return id;
    }

    /**
     * Gets the name of the room.
     * @return The room name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the renovation that this room is for.
     * @return The renovation.
     */
    public Renovation getRenovation() {
        return renovation;
    }

    /**
     * Sets the renovation that this room is for.
     * @param renovation The renovation.
     */
    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
        if (renovation != null && !renovation.getRooms().contains(this)) {
            renovation.addRoom(this);
        }
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", renovation=" + renovation.getId() +
                '}';
    }
}
