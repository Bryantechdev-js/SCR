package com.schoolsystem.model;

public class SchoolClass {
    private int id; private String name, description;
    public SchoolClass() {} public SchoolClass(int id, String name) { this.id=id; this.name=name; }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public String getDescription() { return description; } public void setDescription(String v) { description=v; }
    @Override public String toString() { return name; }
}
