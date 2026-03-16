package com.schoolsystem.util;

import com.schoolsystem.model.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private SessionManager() {}
    public static SessionManager getInstance() { if (instance==null) instance=new SessionManager(); return instance; }
    public void setCurrentUser(User u) { currentUser=u; }
    public User getCurrentUser() { return currentUser; }
    public boolean isLoggedIn() { return currentUser!=null; }
    public boolean isAdmin() { return currentUser!=null && currentUser.isAdmin(); }
    public boolean isLecturer() { return currentUser!=null && currentUser.isLecturer(); }
    public void logout() { currentUser=null; }
}
