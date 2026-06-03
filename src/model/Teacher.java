package model;

public class Teacher extends User {
    private int teacherId;
    private String title;

    public Teacher(int teacherId, int userId, String name, String email, String title) {
        this(teacherId, userId, name, email, "", title, null);
    }

    public Teacher(int teacherId, int userId, String name, String email, String password, String title,
                   String facultyName) {
        super(userId, name, email, password, Role.TEACHER, facultyName);
        this.teacherId = teacherId;
        this.title = title;
    }

    public Teacher(String name, String email, String title) {
        this(0, 0, name, email, "", title, null);
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "Teacher{" +
                "teacherId=" + teacherId +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", title='" + title + '\'' +
                '}';
    }
}
