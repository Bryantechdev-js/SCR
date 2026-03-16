package com.schoolsystem.dao;
import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.GradingRule;
import java.sql.*;
import java.util.*;
public class GradingRuleDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }
    public List<GradingRule> getAll() {
        List<GradingRule> list=new ArrayList<>();
        try (ResultSet rs=c().createStatement().executeQuery("SELECT * FROM grading_rules ORDER BY min_score DESC")) {
            while(rs.next()){ GradingRule r=new GradingRule(); r.setId(rs.getInt("id")); r.setGrade(rs.getString("grade")); r.setMinScore(rs.getDouble("min_score")); r.setMaxScore(rs.getDouble("max_score")); r.setRemark(rs.getString("remark")); r.setGpaPoints(rs.getDouble("gpa_points")); list.add(r); }
        } catch(SQLException e){ e.printStackTrace(); }
        return list;
    }
    public boolean update(GradingRule r) {
        try (PreparedStatement ps=c().prepareStatement("UPDATE grading_rules SET grade=?,min_score=?,max_score=?,remark=?,gpa_points=? WHERE id=?")) {
            ps.setString(1,r.getGrade()); ps.setDouble(2,r.getMinScore()); ps.setDouble(3,r.getMaxScore()); ps.setString(4,r.getRemark()); ps.setDouble(5,r.getGpaPoints()); ps.setInt(6,r.getId()); return ps.executeUpdate()>0;
        } catch(SQLException e){ e.printStackTrace(); return false; }
    }
    public boolean create(GradingRule r) {
        try (PreparedStatement ps=c().prepareStatement("INSERT INTO grading_rules(grade,min_score,max_score,remark,gpa_points) VALUES(?,?,?,?,?)")) {
            ps.setString(1,r.getGrade()); ps.setDouble(2,r.getMinScore()); ps.setDouble(3,r.getMaxScore()); ps.setString(4,r.getRemark()); ps.setDouble(5,r.getGpaPoints()); return ps.executeUpdate()>0;
        } catch(SQLException e){ e.printStackTrace(); return false; }
    }
    public boolean delete(int id) {
        try (PreparedStatement ps=c().prepareStatement("DELETE FROM grading_rules WHERE id=?")) { ps.setInt(1,id); return ps.executeUpdate()>0; } catch(SQLException e){ return false; }
    }
}
