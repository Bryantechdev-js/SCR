package com.schoolsystem.model;

public class GradingRule {
    private int id; private String grade, remark;
    private double minScore, maxScore, gpaPoints;
    public GradingRule() {}
    public GradingRule(String grade, double min, double max, String remark, double gpa) { this.grade=grade; this.minScore=min; this.maxScore=max; this.remark=remark; this.gpaPoints=gpa; }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public String getGrade() { return grade; } public void setGrade(String v) { grade=v; }
    public String getRemark() { return remark; } public void setRemark(String v) { remark=v; }
    public double getMinScore() { return minScore; } public void setMinScore(double v) { minScore=v; }
    public double getMaxScore() { return maxScore; } public void setMaxScore(double v) { maxScore=v; }
    public double getGpaPoints() { return gpaPoints; } public void setGpaPoints(double v) { gpaPoints=v; }
    @Override public String toString() { return grade + ": " + minScore + "\u2013" + maxScore + " (" + remark + ")"; }
}
