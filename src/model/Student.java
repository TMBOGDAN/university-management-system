package model;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private int studentId;
    private int facultyId;
    private List<Grade> grades;

    public Student(int studentId, int userId, String name, String email, int facultyId) {
        this(studentId, userId, name, email, "", facultyId, null);
    }

    public Student(int studentId, int userId, String name, String email, String password, int facultyId,
                   String facultyName) {
        super(userId, name, email, password, Role.STUDENT, facultyName);
        this.studentId = studentId;
        this.facultyId = facultyId;
        this.grades = new ArrayList<>();
    }

    public Student(String name, String email) {
        this(0, 0, name, email, "", 0, null);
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

    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", facultyId=" + facultyId +
                ", grades=" + grades.size() +
                '}';
    }
}
