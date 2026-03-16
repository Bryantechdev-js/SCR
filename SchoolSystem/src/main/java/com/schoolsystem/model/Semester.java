package com.schoolsystem.model;

public class Semester {
    private int id; private String name, academicYear; private boolean current;
    public Semester() {} public Semester(int id, String name, String year, boolean current) { this.id=id; this.name=name; this.academicYear=year; this.current=current; }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public String getAcademicYear() { return academicYear; } public void setAcademicYear(String v) { academicYear=v; }
    public boolean isCurrent() { return current; } public void setCurrent(boolean v) { current=v; }
    @Override public String toString() { return name + " — " + academicYear; }
}
