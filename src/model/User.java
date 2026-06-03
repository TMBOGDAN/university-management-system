package model;

import java.util.Objects;

public class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private Role role;
    private String facultyName;

    public User(int id, String name, String email, String password, Role role) {
        this(id, name, email, password, role, null);
    }

    public User(int id, String name, String email, String password, Role role, String facultyName) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = Objects.requireNonNull(role, "role cannot be null");
        this.facultyName = facultyName;
    }

    public User(String email, String password, boolean isAdmin) {
        this(email, password, isAdmin ? Role.ADMIN : Role.STUDENT);
    }

    public User(String email, String password, Role role) {
        this.id = 0;
        this.name = "";
        this.email = email;
        this.password = password;
        this.role = Objects.requireNonNull(role, "role cannot be null");
        this.facultyName = null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public int getRoleId() {
        return role.getDbId();
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isTeacher() {
        return role == Role.TEACHER;
    }

    public boolean isStudent() {
        return role == Role.STUDENT;
    }
}
