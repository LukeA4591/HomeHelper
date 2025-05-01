package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class TagKey implements Serializable {

    @Column(name = "Tag", nullable = false)
    private String tag;

    @Column(name = "Renovation", nullable = false)
    private long renovationId;

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public long getRenovationId() { return renovationId; }
    public void setRenovationId(long renovationId) { this.renovationId = renovationId; }

}
