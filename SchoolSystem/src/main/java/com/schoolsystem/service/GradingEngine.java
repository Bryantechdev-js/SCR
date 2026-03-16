package com.schoolsystem.service;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.GradingRule;
import com.schoolsystem.model.Mark;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradingEngine {

    public static List<GradingRule> loadRules() {
        List<GradingRule> list = new ArrayList<>();
        try (ResultSet rs = DatabaseConfig.getConnection().createStatement()
                .executeQuery("SELECT * FROM grading_rules ORDER BY min_score DESC")) {
            while (rs.next()) {
                GradingRule r = new GradingRule();
                r.setId(rs.getInt("id")); r.setGrade(rs.getString("grade"));
                r.setMinScore(rs.getDouble("min_score")); r.setMaxScore(rs.getDouble("max_score"));
                r.setRemark(rs.getString("remark")); r.setGpaPoints(rs.getDouble("gpa_points"));
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static void applyGrade(Mark m) {
        double total = m.getTestScore() + m.getExamScore();
        m.setTotalScore(total);
        for (GradingRule r : loadRules()) {
            if (total >= r.getMinScore() && total <= r.getMaxScore()) {
                m.setGrade(r.getGrade()); m.setRemark(r.getRemark()); m.setGpaPoints(r.getGpaPoints());
                return;
            }
        }
        m.setGrade("F"); m.setRemark("Fail"); m.setGpaPoints(0);
    }

    public static double computeGPA(List<Mark> marks) {
        if (marks.isEmpty()) return 0;
        return Math.round(marks.stream().mapToDouble(Mark::getGpaPoints).average().orElse(0) * 100) / 100.0;
    }

    public static double computeAverage(List<Mark> marks) {
        if (marks.isEmpty()) return 0;
        return Math.round(marks.stream().mapToDouble(Mark::getTotalScore).average().orElse(0) * 100) / 100.0;
    }

    public static String overallRemark(double gpa) {
        if (gpa >= 3.5) return "Excellent — Promoted with Distinction";
        if (gpa >= 3.0) return "Very Good — Promoted";
        if (gpa >= 2.0) return "Good — Promoted";
        if (gpa >= 1.0) return "Pass — Promoted";
        return "Fail — Repeat Class";
    }
}
