package com.schoolsystem.model;

public class User {
    private int id;
    private String username, password, fullName, email, phone, role;
    private boolean active;

    public User() {}
    public User(int id, String username, String fullName, String email, String phone, String role, boolean active) {
        this.id=id; this.username=username; this.fullName=fullName;
        this.email=email; this.phone=phone; this.role=role; this.active=active;
    }

    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getUsername() { return username; } public void setUsername(String v) { username=v; }
    public String getPassword() { return password; } public void setPassword(String v) { password=v; }
    public String getFullName() { return fullName; } public void setFullName(String v) { fullName=v; }
    public String getEmail() { return email; } public void setEmail(String v) { email=v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone=v; }
    public String getRole() { return role; } public void setRole(String v) { role=v; }
    public boolean isActive() { return active; } public void setActive(boolean v) { active=v; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isLecturer() { return "LECTURER".equals(role); }
    @Override public String toString() { return fullName + " (" + username + ")"; }
}
