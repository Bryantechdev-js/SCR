package com.schoolsystem.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Mark {
    private int id, studentId, subjectId, classId, semesterId;
    private String studentName, studentNumber, subjectName;
    
    private final DoubleProperty testScore = new SimpleDoubleProperty(0.0);
    private final DoubleProperty examScore = new SimpleDoubleProperty(0.0);
    // Add this field back for the DAO/Database
    private double totalScore; 
    private final StringProperty grade = new SimpleStringProperty("-");
    private final StringProperty remark = new SimpleStringProperty("-");
    private double gpaPoints;

    public int getId() { return id; } public void setId(int v) { id=v; }
    public int getStudentId() { return studentId; } public void setStudentId(int v) { studentId=v; }
    public int getSubjectId() { return subjectId; } public void setSubjectId(int v) { subjectId=v; }
    public int getClassId() { return classId; } public void setClassId(int v) { classId=v; }
    public int getSemesterId() { return semesterId; } public void setSemesterId(int v) { semesterId=v; }
    public String getStudentName() { return studentName; } public void setStudentName(String v) { studentName=v; }
    public String getStudentNumber() { return studentNumber; } public void setStudentNumber(String v) { studentNumber=v; }
    public String getSubjectName() { return subjectName; } public void setSubjectName(String v) { subjectName=v; }

    public DoubleProperty testScoreProperty() { return testScore; }
    public DoubleProperty examScoreProperty() { return examScore; }
    public StringProperty gradeProperty() { return grade; }
    public StringProperty remarkProperty() { return remark; }

    public double getTestScore() { return testScore.get(); } 
    public void setTestScore(double v) { this.testScore.set(v); }

    public double getExamScore() { return examScore.get(); } 
    public void setExamScore(double v) { this.examScore.set(v); }

    // Logic for the UI
    public double getTotalScore() { 
        return getTestScore() + getExamScore(); 
    }
    
    // Setter for the DAO/Database (This fixes your build errors!)
    public void setTotalScore(double v) { this.totalScore = v; }

    public double getGpaPoints() { return gpaPoints; } 
    public void setGpaPoints(double v) { gpaPoints=v; }
    
    public String getGrade() { return grade.get(); } 
    public void setGrade(String v) { this.grade.set(v); }
    
    public String getRemark() { return remark.get(); } 
    public void setRemark(String v) { this.remark.set(v); }
}