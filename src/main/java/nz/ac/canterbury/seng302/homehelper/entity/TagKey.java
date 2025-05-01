package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.io.Serializable;

@Embeddable
public class TagKey implements Serializable {

    @Column(name = "Tag", nullable = false)
    private String tag;

    @Id
    @ManyToOne
    @JoinColumn(name = "Renovation", nullable = false)
    private Renovation renovation;

    public TagKey() {}

}
