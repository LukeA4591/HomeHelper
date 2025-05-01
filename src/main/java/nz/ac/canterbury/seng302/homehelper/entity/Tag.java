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

    public Tag() {}

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }


    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
        // TODO: implement renovation.addTag
//        if (renovation != null && !renovation.getTags().contains(this)) {
//            renovation.addTag(this);
//        }
    }

    public Renovation getRenovation() { return renovation; }

}
