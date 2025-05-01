package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
@IdClass(TagKey.class)
public class Tag {

    @Id
    private String tag;

    @Id
    @ManyToOne
    @JoinColumn(name = "Renovation", nullable = false)
    private Renovation renovation;

    /**
     * Empty JPA constructor
     */
    public Tag() {}

    /**
     * Constructor with parameters
     * @param tag           Tag string
     * @param renovation    Renovation to attach to
     */
    public Tag(String tag, Renovation renovation) {
        this.tag = tag;
        this.renovation = renovation;
    }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public Renovation getRenovation() { return renovation; }
    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
        if (renovation != null && !renovation.getTags().contains(this)) {
            renovation.addTag(this);
        }
    }

}
