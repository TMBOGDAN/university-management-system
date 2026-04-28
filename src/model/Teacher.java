package model;

public class Teacher extends Person {
    private String title;

    public Teacher(String name, String email, String title) {
        super(name, email);
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
