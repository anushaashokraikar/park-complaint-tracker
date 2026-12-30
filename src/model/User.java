package src.model;

/**
 * Represents a registered user in the Park Maintenance Complaint Tracker.
 */
public class User {
    public enum Role { CITIZEN, ADMIN, STAFF }

    private String username;
    private String password;
    private String fullName;
    private String contact;
    private Role role;

    public User(String username, String password, Role role) {
        this(username, password, username, "", role);
    }

    public User(String username, String password, String fullName, String contact, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = (fullName == null || fullName.isBlank()) ? username : fullName;
        this.contact = contact == null ? "" : contact;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getContact() { return contact; }
    public Role getRole() { return role; }
}
