package model;

public class User {
    private String username;
    private String password;
    private String fullName;
    private String role; // CUSTOMER, TELLER, ADMIN
    private int failedAttempts = 0;
    private boolean isLocked = false;

    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public void incrementFailedAttempts() {
        this.failedAttempts++;
        if (this.failedAttempts >= 5) this.isLocked = true;
    }

    public void resetAttempts() { this.failedAttempts = 0; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isLocked() { return isLocked; }
    public String getFullName() { return fullName; }
}