package com.schoolsystem.dao;
import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.Mark;
import com.schoolsystem.service.GradingEngine;
import com.schoolsystem.util.SessionManager;
import java.sql.*;
import java.util.*;
public class MarkDAO {
    private Connection c() { return DatabaseConfig.getConnection(); }
    public boolean saveOrUpdate(Mark m) {
        GradingEngine.applyGrade(m);
        double total = m.getTestScore()+m.getExamScore(); m.setTotalScore(total);
        try (PreparedStatement chk=c().prepareStatement("SELECT id FROM marks WHERE student_id=? AND subject_id=? AND semester_id=?")) {
            chk.setInt(1,m.getStudentId()); chk.setInt(2,m.getSubjectId()); chk.setInt(3,m.getSemesterId());
            try (ResultSet rs=chk.executeQuery()) {
                int uid=SessionManager.getInstance().getCurrentUser()!=null?SessionManager.getInstance().getCurrentUser().getId():0;
                if (rs.next()) {
                    try (PreparedStatement up=c().prepareStatement("UPDATE marks SET test_score=?,exam_score=?,total_score=?,entered_by=?,updated_at=CURRENT_TIMESTAMP WHERE id=?")) {
                        up.setDouble(1,m.getTestScore()); up.setDouble(2,m.getExamScore()); up.setDouble(3,total); up.setInt(4,uid); up.setInt(5,rs.getInt("id")); return up.executeUpdate()>0;
                    }
                } else {
                    try (PreparedStatement ins=c().prepareStatement("INSERT INTO marks(student_id,subject_id,class_id,semester_id,test_score,exam_score,total_score,entered_by) VALUES(?,?,?,?,?,?,?,?)")) {
                        ins.setInt(1,m.getStudentId()); ins.setInt(2,m.getSubjectId()); ins.setInt(3,m.getClassId()); ins.setInt(4,m.getSemesterId()); ins.setDouble(5,m.getTestScore()); ins.setDouble(6,m.getExamScore()); ins.setDouble(7,total); ins.setInt(8,uid); return ins.executeUpdate()>0;
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    public List<Mark> forClassSubjectSemester(int classId,int subjectId,int semId) {
        List<Mark> list=new ArrayList<>();
        String sql="SELECT s.id AS sid,s.student_number,s.first_name,s.last_name,COALESCE(m.test_score,0) ts,COALESCE(m.exam_score,0) es,COALESCE(m.total_score,0) tot FROM students s LEFT JOIN marks m ON s.id=m.student_id AND m.subject_id=? AND m.semester_id=? WHERE s.class_id=? AND s.active=1 ORDER BY s.last_name,s.first_name";
        try (PreparedStatement ps=c().prepareStatement(sql)) {
            ps.setInt(1,subjectId); ps.setInt(2,semId); ps.setInt(3,classId);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) { Mark m=new Mark(); m.setStudentId(rs.getInt("sid")); m.setStudentNumber(rs.getString("student_number")); m.setStudentName(rs.getString("first_name")+" "+rs.getString("last_name")); m.setSubjectId(subjectId); m.setClassId(classId); m.setSemesterId(semId); m.setTestScore(rs.getDouble("ts")); m.setExamScore(rs.getDouble("es")); m.setTotalScore(rs.getDouble("tot")); GradingEngine.applyGrade(m); list.add(m); }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public List<Mark> forStudentSemester(int studentId,int semId) {
        List<Mark> list=new ArrayList<>();
        String sql="SELECT m.*,sub.name AS sname FROM marks m JOIN subjects sub ON m.subject_id=sub.id WHERE m.student_id=? AND m.semester_id=? ORDER BY sub.name";
        try (PreparedStatement ps=c().prepareStatement(sql)) {
            ps.setInt(1,studentId); ps.setInt(2,semId);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) { Mark m=new Mark(); m.setId(rs.getInt("id")); m.setStudentId(studentId); m.setSubjectId(rs.getInt("subject_id")); m.setSubjectName(rs.getString("sname")); m.setClassId(rs.getInt("class_id")); m.setSemesterId(semId); m.setTestScore(rs.getDouble("test_score")); m.setExamScore(rs.getDouble("exam_score")); m.setTotalScore(rs.getDouble("total_score")); GradingEngine.applyGrade(m); list.add(m); }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public int getRank(int studentId,int classId,int semId) {
        String sql="SELECT student_id,SUM(total_score) tot FROM marks WHERE class_id=? AND semester_id=? GROUP BY student_id ORDER BY tot DESC";
        try (PreparedStatement ps=c().prepareStatement(sql)) {
            ps.setInt(1,classId); ps.setInt(2,semId);
            try (ResultSet rs=ps.executeQuery()) { int rank=1; while(rs.next()){ if(rs.getInt("student_id")==studentId) return rank; rank++; } }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    public int countInClass(int classId) {
        try (PreparedStatement ps=c().prepareStatement("SELECT COUNT(*) FROM students WHERE class_id=? AND active=1")) { ps.setInt(1,classId); try(ResultSet rs=ps.executeQuery()){ return rs.next()?rs.getInt(1):0; } } catch(SQLException e){ return 0; }
    }
}
