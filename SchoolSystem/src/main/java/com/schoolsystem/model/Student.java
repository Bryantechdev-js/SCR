package com.schoolsystem.model;

import java.time.LocalDate;

public class Student {
    private int id, classId;
    private String studentNumber, firstName, lastName, gender;
    private String className, guardianName, guardianPhone, address;
    private LocalDate dateOfBirth;
    private boolean active;

    public Student() {}

    public String getFullName() { return firstName + " " + lastName; }

    public int getId() { return id; } public void setId(int v) { id=v; }
    public int getClassId() { return classId; } public void setClassId(int v) { classId=v; }
    public String getStudentNumber() { return studentNumber; } public void setStudentNumber(String v) { studentNumber=v; }
    public String getFirstName() { return firstName; } public void setFirstName(String v) { firstName=v; }
    public String getLastName() { return lastName; } public void setLastName(String v) { lastName=v; }
    public String getGender() { return gender; } public void setGender(String v) { gender=v; }
    public String getClassName() { return className; } public void setClassName(String v) { className=v; }
    public String getGuardianName() { return guardianName; } public void setGuardianName(String v) { guardianName=v; }
    public String getGuardianPhone() { return guardianPhone; } public void setGuardianPhone(String v) { guardianPhone=v; }
    public String getAddress() { return address; } public void setAddress(String v) { address=v; }
    public LocalDate getDateOfBirth() { return dateOfBirth; } public void setDateOfBirth(LocalDate v) { dateOfBirth=v; }
    public boolean isActive() { return active; } public void setActive(boolean v) { active=v; }
    @Override public String toString() { return getFullName() + " [" + studentNumber + "]"; }
}
