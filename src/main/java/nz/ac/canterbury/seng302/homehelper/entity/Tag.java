package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
@IdClass(TagKey.class)
public class Tag {

    @Id
    private String tag;

    @Id
    private long renovationId;


    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public long getRenovationId() { return renovationId; }
    public void setRenovationId(long renovationId) { this.renovationId = renovationId; }

}
