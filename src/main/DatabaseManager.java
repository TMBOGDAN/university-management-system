package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

import model.Admin;
import model.Discipline;
import model.Grade;
import model.Role;
import model.Student;
import model.Teacher;
import model.User;

public class DatabaseManager {

    @FunctionalInterface
    private interface SqlWork {
        void run() throws SQLException;
    }

    private final Connection connection;

    public DatabaseManager() throws SQLException {
        try {
            Class.forName(DatabaseConfig.JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC driver not found. Add jar to classpath.", e);
        }

        this.connection = DriverManager.getConnection(
                DatabaseConfig.DB_URL,
                DatabaseConfig.USER,
                DatabaseConfig.PASS
        );
    }

    private void runInTransaction(SqlWork work) throws SQLException {
        try {
            connection.setAutoCommit(false);
            work.run();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private int insertUser(String name, String email, String password, Role role) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                     "VALUES (?, ?, ?, ?, false) RETURNING id";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setInt(4, role.getDbId());

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt("id");
        }
    }

    private int getRelatedUserId(String tableName, int entityId) throws SQLException {
        String sql = "SELECT user_id FROM " + tableName + " WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, entityId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }
        }

        return -1;
    }

    private int getEntityIdByUserId(String tableName, int userId) throws SQLException {
        String sql = "SELECT id FROM " + tableName + " WHERE user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
        }

        return -1;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("student_id"),
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getInt("faculty_id")
        );
    }

    private Teacher mapTeacher(ResultSet rs) throws SQLException {
        return new Teacher(
                rs.getInt("teacher_id"),
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("title")
        );
    }

    private User mapAuthenticatedUser(ResultSet rs) throws SQLException {
        int userId = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password");
        Role role = Role.fromDbId(rs.getInt("role_id"));

        if (role == Role.ADMIN) {
            return new Admin(userId, name, email, password);
        }

        return new User(userId, name, email, password, role);
    }

    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT id, name, email, password, role_id FROM users WHERE email = ? AND password = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapAuthenticatedUser(rs);
            }
        }

        return null;
    }

    public void createStudent(Student student, String password) throws SQLException {
        ValidationUtils.validateNotEmpty(student.getName(), "Student name");
        ValidationUtils.validateEmail(student.getEmail());
        ValidationUtils.validateNotEmpty(password, "Password");

        runInTransaction(() -> {
            int userId = insertUser(student.getName(), student.getEmail(), password, Role.STUDENT);

            try (PreparedStatement ps = connection.prepareStatement("INSERT INTO students (user_id) VALUES (?)")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        });
    }

    public List<Student> getAllStudents() throws SQLException {
        SortedSet<Student> students = new TreeSet<>(
                Comparator.comparing(Student::getName).thenComparingInt(Student::getStudentId)
        );
        String sql = "SELECT s.id AS student_id, s.user_id, COALESCE(s.faculty_id, 0) AS faculty_id, " +
                     "u.name, u.email FROM students s JOIN users u ON s.user_id = u.id";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }

        return new ArrayList<>(students);
    }

    public void deleteStudent(int studentId) throws SQLException {
        int userId = getRelatedUserId("students", studentId);
        if (userId == -1) {
            return;
        }

        runInTransaction(() -> {
            try (PreparedStatement deleteStudent = connection.prepareStatement("DELETE FROM students WHERE id = ?");
                 PreparedStatement deleteUser = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {
                deleteStudent.setInt(1, studentId);
                deleteStudent.executeUpdate();

                deleteUser.setInt(1, userId);
                deleteUser.executeUpdate();
            }
        });
    }

    public void createTeacher(Teacher teacher, String password) throws SQLException {
        ValidationUtils.validateNotEmpty(teacher.getName(), "Teacher name");
        ValidationUtils.validateEmail(teacher.getEmail());
        ValidationUtils.validateNotEmpty(password, "Password");

        runInTransaction(() -> {
            int userId = insertUser(teacher.getName(), teacher.getEmail(), password, Role.TEACHER);

            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO teachers (user_id, title) VALUES (?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, teacher.getTitle());
                ps.executeUpdate();
            }
        });
    }

    public List<Teacher> getAllTeachers() throws SQLException {
        SortedSet<Teacher> teachers = new TreeSet<>(
                Comparator.comparing(Teacher::getName).thenComparingInt(Teacher::getTeacherId)
        );
        String sql = "SELECT t.id AS teacher_id, t.user_id, COALESCE(t.title, '') AS title, " +
                     "u.name, u.email FROM teachers t JOIN users u ON t.user_id = u.id";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                teachers.add(mapTeacher(rs));
            }
        }

        return new ArrayList<>(teachers);
    }

    public void assignGrade(int studentId, int teacherId, int disciplineId, int gradeValue, String description)
            throws SQLException {
        ValidationUtils.validateGradeValue(gradeValue);

        String sql = "INSERT INTO grades (discipline_id, student_id, teacher_id, grade, description) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, disciplineId);
            ps.setInt(2, studentId);
            ps.setInt(3, teacherId);
            ps.setInt(4, gradeValue);
            ps.setString(5, description);
            ps.executeUpdate();
        }
    }

    public void updateGrade(int gradeId, int newValue) throws SQLException {
        ValidationUtils.validateGradeValue(newValue);

        try (PreparedStatement ps = connection.prepareStatement("UPDATE grades SET grade = ? WHERE id = ?")) {
            ps.setInt(1, newValue);
            ps.setInt(2, gradeId);
            ps.executeUpdate();
        }
    }

    public void deleteGrade(int gradeId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM grades WHERE id = ?")) {
            ps.setInt(1, gradeId);
            ps.executeUpdate();
        }
    }

    public List<Grade> getStudentGrades(int studentId) throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT g.id, g.grade, u.name AS teacher_name, COALESCE(d.name, 'General') AS discipline_name " +
                     "FROM grades g " +
                     "JOIN teachers t ON g.teacher_id = t.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "LEFT JOIN disciplines d ON g.discipline_id = d.discipline_id " +
                     "WHERE g.student_id = ? ORDER BY g.id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                grades.add(new Grade(
                        rs.getInt("id"),
                        rs.getInt("grade"),
                        rs.getString("teacher_name"),
                        rs.getString("discipline_name")
                ));
            }
        }

        return grades;
    }

    public List<Grade> getTeacherGrades(int teacherId) throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT g.id, g.grade, u.name AS student_name, COALESCE(d.name, 'General') AS discipline_name " +
                     "FROM grades g " +
                     "JOIN students s ON g.student_id = s.id " +
                     "JOIN users u ON s.user_id = u.id " +
                     "LEFT JOIN disciplines d ON g.discipline_id = d.discipline_id " +
                     "WHERE g.teacher_id = ? ORDER BY u.name, g.id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                grades.add(new Grade(
                        rs.getInt("id"),
                        rs.getInt("grade"),
                        rs.getString("student_name"),
                        rs.getString("discipline_name")
                ));
            }
        }

        return grades;
    }

    public List<Discipline> getAllDisciplines() throws SQLException {
        List<Discipline> disciplines = new ArrayList<>();
        String sql = "SELECT discipline_id, name, credits FROM disciplines ORDER BY name";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                disciplines.add(new Discipline(
                        rs.getInt("discipline_id"),
                        rs.getString("name"),
                        rs.getInt("credits")
                ));
            }
        }

        return disciplines;
    }

    public int getTeacherIdByUserId(int userId) throws SQLException {
        return getEntityIdByUserId("teachers", userId);
    }

    public int getStudentIdByUserId(int userId) throws SQLException {
        return getEntityIdByUserId("students", userId);
    }

    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }
}
