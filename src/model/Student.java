package model;

import java.util.ArrayList;
import java.util.List;

public class Student extends Person {
    private int studentId;
    private int facultyId;
    private List<Grade> grades;

    public Student(int studentId, String name, String email, int facultyId) {
        super(name, email);
        this.studentId = studentId;
        this.facultyId = facultyId;
        this.grades = new ArrayList<>();
    }

    public Student(String name, String email) {
        super(name, email);
        this.studentId = 0;
        this.facultyId = 0;
        this.grades = new ArrayList<>();
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public List<Grade> getGrades() {
        return grades;
    }

    public void addGrade(Grade grade) {
        this.grades.add(grade);
    }
}
