package com.schoolsystem.dao;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.*;

public class UserDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }

    public User authenticate(String username, String raw) {
        try (PreparedStatement ps = c().prepareStatement(
                "SELECT * FROM users WHERE username=? AND active=1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && BCrypt.checkpw(raw, rs.getString("password")))
                    return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean create(User u) {
        try (PreparedStatement ps = c().prepareStatement(
                "INSERT INTO users(username,password,full_name,email,phone,role) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1,u.getUsername());
            ps.setString(2,BCrypt.hashpw(u.getPassword(),BCrypt.gensalt(12)));
            ps.setString(3,u.getFullName()); ps.setString(4,u.getEmail());
            ps.setString(5,u.getPhone()); ps.setString(6,u.getRole());
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(User u) {
        try (PreparedStatement ps = c().prepareStatement(
                "UPDATE users SET full_name=?,email=?,phone=?,active=? WHERE id=?")) {
            ps.setString(1,u.getFullName()); ps.setString(2,u.getEmail());
            ps.setString(3,u.getPhone()); ps.setInt(4,u.isActive()?1:0); ps.setInt(5,u.getId());
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean resetPassword(int id, String newPass) {
        try (PreparedStatement ps = c().prepareStatement("UPDATE users SET password=? WHERE id=?")) {
            ps.setString(1,BCrypt.hashpw(newPass,BCrypt.gensalt(12))); ps.setInt(2,id);
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deactivate(int id) {
        try (PreparedStatement ps = c().prepareStatement("UPDATE users SET active=0 WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean usernameExists(String username) {
        try (PreparedStatement ps = c().prepareStatement("SELECT COUNT(*) FROM users WHERE username=?")) {
            ps.setString(1,username);
            try (ResultSet rs=ps.executeQuery()) { return rs.next()&&rs.getInt(1)>0; }
        } catch (SQLException e) { return false; }
    }

    public List<User> getLecturers() { return query("SELECT * FROM users WHERE role='LECTURER' ORDER BY full_name"); }
    public List<User> getAll()       { return query("SELECT * FROM users ORDER BY full_name"); }

    private List<User> query(String sql) {
        List<User> list = new ArrayList<>();
        try (ResultSet rs = c().createStatement().executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int count() {
        try (ResultSet rs = c().createStatement().executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id")); u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("full_name")); u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone")); u.setRole(rs.getString("role"));
        u.setActive(rs.getInt("active")==1);
        return u;
    }
}
