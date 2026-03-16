package com.schoolsystem.service;
import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.util.SessionManager;
import java.sql.*;
public class AuditService {
    public static void log(String action, String detail) {
        int uid = SessionManager.getInstance().getCurrentUser()!=null ? SessionManager.getInstance().getCurrentUser().getId() : 0;
        try (PreparedStatement ps=DatabaseConfig.getConnection().prepareStatement("INSERT INTO audit_log(user_id,action,detail) VALUES(?,?,?)")) {
            ps.setInt(1,uid); ps.setString(2,action); ps.setString(3,detail); ps.executeUpdate();
        } catch (SQLException ignored) {}
    }
}
