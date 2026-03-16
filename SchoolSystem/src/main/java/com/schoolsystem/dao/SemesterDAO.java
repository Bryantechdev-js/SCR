package com.schoolsystem.dao;
import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.Semester;
import java.sql.*;
import java.util.*;
public class SemesterDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }
    public boolean create(Semester s) {
        try (PreparedStatement ps=c().prepareStatement("INSERT INTO semesters(name,academic_year,is_current) VALUES(?,?,?)")) {
            ps.setString(1,s.getName()); ps.setString(2,s.getAcademicYear()); ps.setInt(3,s.isCurrent()?1:0); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public boolean update(Semester s) {
        try (PreparedStatement ps=c().prepareStatement("UPDATE semesters SET name=?,academic_year=?,is_current=? WHERE id=?")) {
            ps.setString(1,s.getName()); ps.setString(2,s.getAcademicYear()); ps.setInt(3,s.isCurrent()?1:0); ps.setInt(4,s.getId()); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public void setCurrent(int id) {
        try (Statement st=c().createStatement()) { st.execute("UPDATE semesters SET is_current=0"); } catch(SQLException e){ e.printStackTrace(); }
        try (PreparedStatement ps=c().prepareStatement("UPDATE semesters SET is_current=1 WHERE id=?")) { ps.setInt(1,id); ps.executeUpdate(); } catch(SQLException e){ e.printStackTrace(); }
    }
    public Semester getCurrent() {
        try (ResultSet rs=c().createStatement().executeQuery("SELECT * FROM semesters WHERE is_current=1 LIMIT 1")) { return rs.next()?map(rs):null; } catch(SQLException e){ return null; }
    }
    public List<Semester> getAll() {
        List<Semester> list=new ArrayList<>();
        try (ResultSet rs=c().createStatement().executeQuery("SELECT * FROM semesters ORDER BY id DESC")) { while(rs.next()) list.add(map(rs)); } catch(SQLException e){ e.printStackTrace(); }
        return list;
    }
    private Semester map(ResultSet rs) throws SQLException { return new Semester(rs.getInt("id"),rs.getString("name"),rs.getString("academic_year"),rs.getInt("is_current")==1); }
}
