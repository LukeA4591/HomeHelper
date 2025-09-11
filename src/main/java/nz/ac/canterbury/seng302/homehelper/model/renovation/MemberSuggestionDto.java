package nz.ac.canterbury.seng302.homehelper.model.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.user.User;

public class MemberSuggestionDto {

    private Long id;
    private String fname;
    private String lname;
    private String email;

    public MemberSuggestionDto(User user) {
        this.id = user.getId();
        this.fname = user.getFname();
        this.lname = user.getLname();
        this.email = user.getEmail();
    }

    public Long getId() { return id; }
    public String getFname() { return fname; }
    public String getLname() { return lname; }
    public String getEmail() { return email; }
}
