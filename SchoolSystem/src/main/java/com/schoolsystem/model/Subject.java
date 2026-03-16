package com.schoolsystem.model;

public class Subject {
    private int id; private String name, code, description;
    public Subject() {} public Subject(int id, String name, String code) { this.id=id; this.name=name; this.code=code; }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public String getCode() { return code; } public void setCode(String v) { code=v; }
    public String getDescription() { return description; } public void setDescription(String v) { description=v; }
    @Override public String toString() { return name + " (" + code + ")"; }
}
