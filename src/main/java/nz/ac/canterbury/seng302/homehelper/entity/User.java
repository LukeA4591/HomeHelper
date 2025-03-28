package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for a user to be put into the database
 * Note the @link{Entity} annotation required for declaring this as a persistence entity
 */
@Entity(name = "RENOVATION_USER")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String fname;

    @Column(nullable = false)
    private String lname;

    @Column(nullable = false)
    private String password;

    @Column //(nullable = false)
    private String image = "images/PlaceholderIcon.png";

    @Column
    private LocalDateTime createdTimestamp;

    @Column
    private boolean activated;

    @Transient
    private String retypePassword;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private List<Authority> userRoles = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Renovation> renovations = new ArrayList<>();


    /**
     * Empty constructor for JPA
     */
    public User() {
    }

    /**
     * Constructor for the user entity
     * @param fname first name of user
     * @param lname last name of user
     * @param email emal of user
     * @param password password of user (hashed if it comes from the DB)
     * @param retypePassword retyped password from user
     */
    public User(String fname, String lname, String email, String password, String retypePassword) {
        this.fname = fname;
        this.lname = lname;
        this.email = email;
        this.password = password;
        this.retypePassword = retypePassword;
        this.image = "images/PlaceholderIcon.png";
        userRoles = new ArrayList<>();
        this.createdTimestamp = LocalDateTime.now();
    }

    /**
     * Grants a user a given authority
     * Copied from Spring Security Handout
     * @param authority the authority we want to give to a user
     */
    public void grantAuthority(String authority) {
        if (userRoles == null) {
            userRoles = new ArrayList<>();
        }
        userRoles.add(new Authority(authority));
    }

    /**
     * Gets a user's given authorities
     * Copied from Spring Security Handout
     * @return list of authorities to give
     */
    public List<GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (this.userRoles != null) {
            this.userRoles.forEach(authority -> authorities.add(new SimpleGrantedAuthority(authority.getRole())));
        }
        return authorities;
    }

    public void setId(Long id) { this.id = id; }

    public void setFname(String fname) {this.fname = fname;}

    public void setLname(String lname) {this.lname = lname;}

    public void setEmail(String email) {this.email = email;}

    public void setPassword(String password) {this.password = password;}

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) { this.createdTimestamp = createdTimestamp; }

    public void setRetypePassword(String retypePassword) {this.retypePassword = retypePassword;}

    public void setImage(String image) { this.image = image; }

    public Long getId() { return id;}

    public String getFname() {
        return fname;
    }

    public String getLname() {
        return lname;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public LocalDateTime getCreatedTimestamp() { return createdTimestamp; }

    public String getRetypePassword() {
        return retypePassword;
    }

    public String getImage() { return image; }

    /**
     * Gets the renovations included with this user
     * @return A list of renovations
     */
    public List<Renovation> getRenovations() {return renovations;}

    /**
     * Adds a new renovation to this user
     * @param renovation the renovation to add
     */
    public void addRenovation(Renovation renovation) {
        if (!renovations.contains(renovation)) {
            renovations.add(renovation);
            renovation.setUser(this);
        }
    }


    public void setActivated(boolean activated) { this.activated = activated; }

    public boolean isActivated() { return activated; }
}
