package model;

public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String role; // "STUDENT" or "FACULTY"
    private int personId; // FK into students.id or faculty.id

    public User() {}

    public User(int id, String username, String passwordHash, String role, int personId) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.personId = personId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getPersonId() { return personId; }
    public void setPersonId(int personId) { this.personId = personId; }
}
