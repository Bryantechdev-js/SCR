package com.schoolsystem.dao;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.*;

import java.sql.*;
import java.util.*;

public class ClassDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }

    public boolean create(SchoolClass sc) {
        try (PreparedStatement ps = c().prepareStatement("INSERT INTO classes(name,description) VALUES(?,?)")) {
            ps.setString(1,sc.getName()); ps.setString(2,sc.getDescription()); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean update(SchoolClass sc) {
        try (PreparedStatement ps = c().prepareStatement("UPDATE classes SET name=?,description=? WHERE id=?")) {
            ps.setString(1,sc.getName()); ps.setString(2,sc.getDescription()); ps.setInt(3,sc.getId()); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean delete(int id) {
        try (PreparedStatement ps = c().prepareStatement("DELETE FROM classes WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public List<SchoolClass> getAll() {
        List<SchoolClass> list = new ArrayList<>();
        try (ResultSet rs = c().createStatement().executeQuery("SELECT * FROM classes ORDER BY name")) {
            while (rs.next()) { SchoolClass sc=new SchoolClass(); sc.setId(rs.getInt("id")); sc.setName(rs.getString("name")); sc.setDescription(rs.getString("description")); list.add(sc); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public int count() {
        try (ResultSet rs = c().createStatement().executeQuery("SELECT COUNT(*) FROM classes")) { return rs.next()?rs.getInt(1):0; } catch (SQLException e) { return 0; }
    }
    public boolean assignSubject(int classId, int subjectId, Integer lecturerId) {
        String sql = DatabaseConfig.isMySQL()
            ? "INSERT IGNORE INTO class_subjects(class_id,subject_id,lecturer_id) VALUES(?,?,?)"
            : "INSERT OR IGNORE INTO class_subjects(class_id,subject_id,lecturer_id) VALUES(?,?,?)";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            ps.setInt(1,classId); ps.setInt(2,subjectId);
            if (lecturerId!=null) ps.setInt(3,lecturerId); else ps.setNull(3,Types.INTEGER);
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean removeSubject(int classId, int subjectId) {
        try (PreparedStatement ps = c().prepareStatement("DELETE FROM class_subjects WHERE class_id=? AND subject_id=?")) {
            ps.setInt(1,classId); ps.setInt(2,subjectId); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public List<Integer> getSubjectIds(int classId) {
        List<Integer> list=new ArrayList<>();
        try (PreparedStatement ps = c().prepareStatement("SELECT subject_id FROM class_subjects WHERE class_id=?")) {
            ps.setInt(1,classId); try (ResultSet rs=ps.executeQuery()) { while(rs.next()) list.add(rs.getInt(1)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public List<Integer> getClassIdsForLecturer(int lecId) {
        List<Integer> list=new ArrayList<>();
        try (PreparedStatement ps = c().prepareStatement("SELECT DISTINCT class_id FROM class_subjects WHERE lecturer_id=?")) {
            ps.setInt(1,lecId); try (ResultSet rs=ps.executeQuery()) { while(rs.next()) list.add(rs.getInt(1)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
