package model;

public class Admin extends User {

    public Admin(int userId, String name, String email) {
        this(userId, name, email, "");
    }

    public Admin(int userId, String name, String email, String password) {
        super(userId, name, email, password, Role.ADMIN);
    }

    public Admin(String name, String email) {
        this(0, name, email, "");
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                '}';
    }
}
