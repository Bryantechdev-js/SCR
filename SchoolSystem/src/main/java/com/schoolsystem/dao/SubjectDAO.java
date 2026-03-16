package com.schoolsystem.dao;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.Subject;

import java.sql.*;
import java.util.*;

public class SubjectDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }

    public boolean create(Subject s) {
        try (PreparedStatement ps = c().prepareStatement("INSERT INTO subjects(name,code,description) VALUES(?,?,?)")) {
            ps.setString(1,s.getName()); ps.setString(2,s.getCode()); ps.setString(3,s.getDescription());
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean update(Subject s) {
        try (PreparedStatement ps = c().prepareStatement("UPDATE subjects SET name=?,code=?,description=? WHERE id=?")) {
            ps.setString(1,s.getName()); ps.setString(2,s.getCode()); ps.setString(3,s.getDescription()); ps.setInt(4,s.getId());
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean delete(int id) {
        try (PreparedStatement ps = c().prepareStatement("DELETE FROM subjects WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public List<Subject> getAll() {
        List<Subject> list=new ArrayList<>();
        try (ResultSet rs = c().createStatement().executeQuery("SELECT * FROM subjects ORDER BY name")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public List<Subject> byClass(int classId) {
        List<Subject> list=new ArrayList<>();
        try (PreparedStatement ps = c().prepareStatement("SELECT s.* FROM subjects s JOIN class_subjects cs ON s.id=cs.subject_id WHERE cs.class_id=? ORDER BY s.name")) {
            ps.setInt(1,classId);
            try (ResultSet rs=ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public boolean codeExists(String code) {
        try (PreparedStatement ps = c().prepareStatement("SELECT COUNT(*) FROM subjects WHERE code=?")) {
            ps.setString(1,code); try (ResultSet rs=ps.executeQuery()) { return rs.next()&&rs.getInt(1)>0; }
        } catch (SQLException e) { return false; }
    }
    public int count() {
        try (ResultSet rs = c().createStatement().executeQuery("SELECT COUNT(*) FROM subjects")) { return rs.next()?rs.getInt(1):0; } catch (SQLException e) { return 0; }
    }
    private Subject map(ResultSet rs) throws SQLException {
        Subject s=new Subject(); s.setId(rs.getInt("id")); s.setName(rs.getString("name")); s.setCode(rs.getString("code")); s.setDescription(rs.getString("description")); return s;
    }
}
