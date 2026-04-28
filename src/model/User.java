package model;

import main.RoleConstants;

public class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private int roleId;
    private String facultyName;
    private boolean isAdmin;

    public User(int id, String name, String email, String password, int roleId, boolean isAdmin) {
        this(id, name, email, password, roleId, null, isAdmin);
    }

    public User(int id, String name, String email, String password, int roleId, String facultyName, boolean isAdmin) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.roleId = roleId;
        this.facultyName = facultyName;
        this.isAdmin = isAdmin;
    }

    public User(String email, String password, boolean isAdmin) {
        this.id = 0;
        this.name = "";
        this.email = email;
        this.password = password;
        this.roleId = isAdmin ? RoleConstants.ADMIN_ROLE_ID : RoleConstants.STUDENT_ROLE_ID;
        this.facultyName = null;
        this.isAdmin = isAdmin;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public int getRoleId() {
        return roleId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public boolean isTeacher() {
        return roleId == RoleConstants.TEACHER_ROLE_ID;
    }

    public boolean isStudent() {
        return roleId == RoleConstants.STUDENT_ROLE_ID;
    }
}
