package com.schoolsystem.dao;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.Student;
import java.sql.*;
import java.util.*;

public class StudentDAO {

    private Connection c() { return DatabaseConfig.getConnection(); }

    public boolean create(Student s) {
        String sql = "INSERT INTO students(student_number,first_name,last_name," +
                     "date_of_birth,gender,class_id,guardian_name,guardian_phone,address) " +
                     "VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            if (s.getDateOfBirth() != null) {
                ps.setDate(4, java.sql.Date.valueOf(s.getDateOfBirth()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, s.getGender());
            ps.setInt(6, s.getClassId());
            ps.setString(7, s.getGuardianName());
            ps.setString(8, s.getGuardianPhone());
            ps.setString(9, s.getAddress());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Student s) {
        String sql = "UPDATE students SET first_name=?,last_name=?,date_of_birth=?,gender=?," +
                     "class_id=?,guardian_name=?,guardian_phone=?,address=?,active=? WHERE id=?";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            if (s.getDateOfBirth() != null) {
                ps.setDate(3, java.sql.Date.valueOf(s.getDateOfBirth()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, s.getGender());
            ps.setInt(5, s.getClassId());
            ps.setString(6, s.getGuardianName());
            ps.setString(7, s.getGuardianPhone());
            ps.setString(8, s.getAddress());
            ps.setInt(9, s.isActive() ? 1 : 0);
            ps.setInt(10, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (PreparedStatement ps = c().prepareStatement(
                "UPDATE students SET active=0 WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Student> getAll() {
        return query("SELECT s.*,c.name AS class_name FROM students s " +
                     "LEFT JOIN classes c ON s.class_id=c.id " +
                     "WHERE s.active=1 ORDER BY s.last_name,s.first_name");
    }

    public List<Student> byClass(int classId) {
        String sql = "SELECT s.*,c.name AS class_name FROM students s " +
                     "LEFT JOIN classes c ON s.class_id=c.id " +
                     "WHERE s.class_id=? AND s.active=1 ORDER BY s.last_name,s.first_name";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            ps.setInt(1, classId);
            return from(ps.executeQuery());
        } catch (SQLException e) { e.printStackTrace(); return new ArrayList<>(); }
    }

    public List<Student> search(String kw) {
        String sql = "SELECT s.*,c.name AS class_name FROM students s " +
                     "LEFT JOIN classes c ON s.class_id=c.id " +
                     "WHERE s.active=1 AND " +
                     "(s.first_name LIKE ? OR s.last_name LIKE ? OR s.student_number LIKE ?) " +
                     "ORDER BY s.last_name";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            String k = "%" + kw + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            return from(ps.executeQuery());
        } catch (SQLException e) { e.printStackTrace(); return new ArrayList<>(); }
    }

    public Student byId(int id) {
        String sql = "SELECT s.*,c.name AS class_name FROM students s " +
                     "LEFT JOIN classes c ON s.class_id=c.id WHERE s.id=?";
        try (PreparedStatement ps = c().prepareStatement(sql)) {
            ps.setInt(1, id);
            List<Student> r = from(ps.executeQuery());
            return r.isEmpty() ? null : r.get(0);
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }

    public int count() {
        try (ResultSet rs = c().createStatement()
                .executeQuery("SELECT COUNT(*) FROM students WHERE active=1")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    public int countByClass(int classId) {
        try (PreparedStatement ps = c().prepareStatement(
                "SELECT COUNT(*) FROM students WHERE class_id=? AND active=1")) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (SQLException e) { return 0; }
    }

    public String nextNumber() {
        try (ResultSet rs = c().createStatement()
                .executeQuery("SELECT COUNT(*) FROM students")) {
            int n = rs.next() ? rs.getInt(1) + 1 : 1;
            return String.format("STU%04d", n);
        } catch (SQLException e) { return "STU0001"; }
    }

    private List<Student> query(String sql) {
        try { return from(c().createStatement().executeQuery(sql)); }
        catch (SQLException e) { e.printStackTrace(); return new ArrayList<>(); }
    }

    private List<Student> from(ResultSet rs) throws SQLException {
        List<Student> list = new ArrayList<>();
        while (rs.next()) {
            Student s = new Student();
            s.setId(rs.getInt("id"));
            s.setStudentNumber(rs.getString("student_number"));
            s.setFirstName(rs.getString("first_name"));
            s.setLastName(rs.getString("last_name"));
            try {
                java.sql.Date d = rs.getDate("date_of_birth");
                if (d != null) s.setDateOfBirth(d.toLocalDate());
            } catch (Exception ignored) {}
            s.setGender(rs.getString("gender"));
            s.setClassId(rs.getInt("class_id"));
            s.setClassName(rs.getString("class_name"));
            s.setGuardianName(rs.getString("guardian_name"));
            s.setGuardianPhone(rs.getString("guardian_phone"));
            s.setAddress(rs.getString("address"));
            s.setActive(rs.getInt("active") == 1);
            list.add(s);
        }
        return list;
    }
}
