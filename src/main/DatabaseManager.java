package main;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Discipline;
import model.Student;
import model.User;
import model.Grade;

import static main.RoleConstants.*;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/CatalogDB";
    private static final String USER = "postgres";
    private static final String PASS = "matei123";

    private Connection connection;

    public DatabaseManager() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC driver not found. Add jar to classpath.", e);
        }

        connection = DriverManager.getConnection(DB_URL, USER, PASS);
        createTables();
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                0
        );
    }

    private int getIdByUserIdFromTable(String tableName, int userId) throws SQLException {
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

    private void createTables() throws SQLException {
        String rolesTable = "CREATE TABLE IF NOT EXISTS roles (" +
                "role_id SERIAL PRIMARY KEY, " +
                "role_name VARCHAR(50) NOT NULL UNIQUE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "email VARCHAR(255) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "is_admin BOOLEAN DEFAULT FALSE, " +
                "role_id INT, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE SET NULL" +
                ")";

        String studentsTable = "CREATE TABLE IF NOT EXISTS students (" +
                "id SERIAL PRIMARY KEY, " +
                "user_id INT NOT NULL UNIQUE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")";

        String teachersTable = "CREATE TABLE IF NOT EXISTS teachers (" +
                "id SERIAL PRIMARY KEY, " +
                "user_id INT NOT NULL UNIQUE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")";

        String disciplinesTable = "CREATE TABLE IF NOT EXISTS disciplines (" +
                "id SERIAL PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "code VARCHAR(50) UNIQUE NOT NULL, " +
                "credits INT, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        String gradesTable = "CREATE TABLE IF NOT EXISTS grades (" +
                "id SERIAL PRIMARY KEY, " +
                "student_id INT NOT NULL, " +
                "teacher_id INT NOT NULL, " +
                "discipline_id INT, " +
                "grade INT NOT NULL CHECK (grade >= 1 AND grade <= 10), " +
                "description VARCHAR(255), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (discipline_id) REFERENCES disciplines(id) ON DELETE SET NULL" +
                ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(rolesTable);
            stmt.execute(usersTable);
            stmt.execute(studentsTable);
            stmt.execute(teachersTable);
            stmt.execute(disciplinesTable);
            stmt.execute(gradesTable);
            createIndexes(stmt);
            insertDefaultData();
        }
    }

    private void createIndexes(Statement stmt) throws SQLException {
        String[] indexes = {
            "CREATE INDEX IF NOT EXISTS idx_users_email ON users(email)",
            "CREATE INDEX IF NOT EXISTS idx_users_role_id ON users(role_id)",
            "CREATE INDEX IF NOT EXISTS idx_students_user_id ON students(user_id)",
            "CREATE INDEX IF NOT EXISTS idx_teachers_user_id ON teachers(user_id)",
            "CREATE INDEX IF NOT EXISTS idx_grades_student_id ON grades(student_id)",
            "CREATE INDEX IF NOT EXISTS idx_grades_teacher_id ON grades(teacher_id)",
            "CREATE INDEX IF NOT EXISTS idx_grades_discipline_id ON grades(discipline_id)",
            "CREATE INDEX IF NOT EXISTS idx_disciplines_code ON disciplines(code)"
        };

        for (String index : indexes) {
            stmt.execute(index);
        }
    }

    private void insertDefaultData() throws SQLException {
        String checkRoles = "SELECT COUNT(*) as cnt FROM roles";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(checkRoles);
            rs.next();
            if (rs.getInt("cnt") == 0) {
                String insertRoles = "INSERT INTO roles (role_id, role_name) VALUES " +
                        "(" + STUDENT_ROLE_ID + ", 'Student'), " +
                        "(" + TEACHER_ROLE_ID + ", 'Teacher'), " +
                        "(" + ADMIN_ROLE_ID + ", 'Admin')";
                stmt.execute(insertRoles);
            }
        }

        String checkUsers = "SELECT COUNT(*) as cnt FROM users";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(checkUsers);
            rs.next();
            if (rs.getInt("cnt") == 0) {
                try {
                    connection.setAutoCommit(false);

                    String insertAdmin = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                            "VALUES ('Admin User', 'admin@catalog.com', 'admin123', " + ADMIN_ROLE_ID + ", true)";
                    stmt.execute(insertAdmin);

                    String insertTeacher = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                            "VALUES ('Dr. John Smith', 'john.smith@catalog.com', 'teacher123', " + TEACHER_ROLE_ID + ", false) RETURNING id";
                    ResultSet rsTeacher = stmt.executeQuery(insertTeacher);
                    rsTeacher.next();
                    int teacherId = rsTeacher.getInt("id");

                    String insertStudent = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                            "VALUES ('Alice Johnson', 'alice.johnson@catalog.com', 'student123', " + STUDENT_ROLE_ID + ", false) RETURNING id";
                    ResultSet rsStudent = stmt.executeQuery(insertStudent);
                    rsStudent.next();
                    int studentUserId = rsStudent.getInt("id");

                    stmt.execute("INSERT INTO teachers (user_id) VALUES (" + teacherId + ")");
                    stmt.execute("INSERT INTO students (user_id) VALUES (" + studentUserId + ")");

                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }
        }
    }

    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT u.id, u.name, u.email, u.password, u.role_id, u.is_admin FROM users u " +
                     "WHERE u.email = ? AND u.password = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getInt("role_id"),
                        rs.getBoolean("is_admin")
                );
            }
        }

        return null;
    }

    public void createStudent(Student student, String password) throws SQLException {
        try {
            connection.setAutoCommit(false);

            String insertUser = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                                "VALUES (?, ?, ?, " + STUDENT_ROLE_ID + ", false) RETURNING id";

            int userId;
            try (PreparedStatement ps = connection.prepareStatement(insertUser)) {
                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setString(3, password);
                ResultSet rs = ps.executeQuery();
                rs.next();
                userId = rs.getInt("id");
            }

            String insertStudent = "INSERT INTO students (user_id) VALUES (?)";
            try (PreparedStatement ps = connection.prepareStatement(insertStudent)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.id, u.name, u.email FROM students s JOIN users u ON s.user_id = u.id";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        }

        return list;
    }

    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT s.id, u.name, u.email FROM students s JOIN users u ON s.user_id = u.id WHERE s.id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
        }

        return null;
    }

    public void deleteStudent(int studentId) throws SQLException {
        try {
            connection.setAutoCommit(false);

            String selectUser = "SELECT user_id FROM students WHERE id = ?";
            int userId = -1;
            try (PreparedStatement ps = connection.prepareStatement(selectUser)) {
                ps.setInt(1, studentId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                }
            }

            if (userId != -1) {
                String deleteStudent = "DELETE FROM students WHERE id = ?";
                try (PreparedStatement ps = connection.prepareStatement(deleteStudent)) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }

                String deleteUser = "DELETE FROM users WHERE id = ?";
                try (PreparedStatement ps = connection.prepareStatement(deleteUser)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void createTeacher(String name, String email, String password) throws SQLException {
        try {
            connection.setAutoCommit(false);

            String insertUser = "INSERT INTO users (name, email, password, role_id, is_admin) " +
                                "VALUES (?, ?, ?, " + TEACHER_ROLE_ID + ", false) RETURNING id";

            int userId;
            try (PreparedStatement ps = connection.prepareStatement(insertUser)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ResultSet rs = ps.executeQuery();
                rs.next();
                userId = rs.getInt("id");
            }

            String insertTeacher = "INSERT INTO teachers (user_id) VALUES (?)";
            try (PreparedStatement ps = connection.prepareStatement(insertTeacher)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<String> getAllTeachers() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT t.id, u.name, u.email FROM teachers t JOIN users u ON t.user_id = u.id";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add("ID: " + rs.getInt("id") + " | Name: " + rs.getString("name") +
                        " | Email: " + rs.getString("email"));
            }
        }

        return list;
    }

    public void deleteTeacher(int teacherId) throws SQLException {
        try {
            connection.setAutoCommit(false);

            String selectUser = "SELECT user_id FROM teachers WHERE id = ?";
            int userId = -1;
            try (PreparedStatement ps = connection.prepareStatement(selectUser)) {
                ps.setInt(1, teacherId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                }
            }

            if (userId != -1) {
                String deleteTeacher = "DELETE FROM teachers WHERE id = ?";
                try (PreparedStatement ps = connection.prepareStatement(deleteTeacher)) {
                    ps.setInt(1, teacherId);
                    ps.executeUpdate();
                }

                String deleteUser = "DELETE FROM users WHERE id = ?";
                try (PreparedStatement ps = connection.prepareStatement(deleteUser)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void assignGrade(int studentId, int teacherId, int disciplineId, int gradeValue, String description) throws SQLException {
        if (gradeValue < 1 || gradeValue > 10) {
            throw new SQLException("Grade value must be between 1 and 10");
        }

        String sql = "INSERT INTO grades (discipline_id, student_id, teacher_id, grade, description) VALUES (?, ?, ?, ?, ?)";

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
        if (newValue < 1 || newValue > 10) {
            throw new SQLException("Grade value must be between 1 and 10");
        }

        String sql = "UPDATE grades SET grade = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newValue);
            ps.setInt(2, gradeId);
            ps.executeUpdate();
        }
    }

    public void deleteGrade(int gradeId) throws SQLException {
        String sql = "DELETE FROM grades WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, gradeId);
            ps.executeUpdate();
        }
    }

    public List<Grade> getStudentGrades(int studentId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.id, g.grade, g.description, u.name as teacher_name, " +
                     "COALESCE(d.name, 'General') as discipline_name " +
                     "FROM grades g " +
                     "JOIN teachers t ON g.teacher_id = t.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "LEFT JOIN disciplines d ON g.discipline_id = d.discipline_id " +
                     "WHERE g.student_id = ? ORDER BY g.id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Grade grade = new Grade(
                        rs.getInt("id"),
                        rs.getInt("grade"),
                        rs.getString("teacher_name"),
                        rs.getString("discipline_name"),
                        rs.getString("description")
                );
                list.add(grade);
            }
        }

        return list;
    }

    public List<Grade> getTeacherGrades(int teacherId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.id, g.student_id, g.grade, g.description, u.name as student_name, " +
                     "COALESCE(d.name, 'General') as discipline_name " +
                     "FROM grades g " +
                     "JOIN students s ON g.student_id = s.id " +
                     "JOIN users u ON s.user_id = u.id " +
                     "LEFT JOIN disciplines d ON g.discipline_id = d.discipline_id " +
                     "WHERE g.teacher_id = ? ORDER BY u.name, g.id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Grade grade = new Grade(
                        rs.getInt("id"),
                        rs.getInt("grade"),
                        rs.getString("student_name"),
                        rs.getString("discipline_name"),
                        rs.getString("description")
                );
                list.add(grade);
            }
        }

        return list;
    }

    public void createDiscipline(String name, String code, int credits) throws SQLException {
        String sql = "INSERT INTO disciplines (name, code, credits) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, code);
            ps.setInt(3, credits);
            ps.executeUpdate();
        }
    }

    public List<Discipline> getAllDisciplines() throws SQLException {
        List<Discipline> list = new ArrayList<>();
        String sql = "SELECT discipline_id, name, code, credits FROM disciplines ORDER BY name";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Discipline(
                        rs.getInt("discipline_id"),
                        rs.getString("name"),
                        rs.getString("code"),
                        rs.getInt("credits")
                ));
            }
        }

        return list;
    }

    public String getDisciplineNameById(int disciplineId) throws SQLException {
        String sql = "SELECT name FROM disciplines WHERE discipline_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, disciplineId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
        }

        return "General";
    }

    public void deleteDiscipline(int disciplineId) throws SQLException {
        String sql = "DELETE FROM disciplines WHERE discipline_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, disciplineId);
            ps.executeUpdate();
        }
    }

    public int getTeacherIdByUserId(int userId) throws SQLException {
        return getIdByUserIdFromTable("teachers", userId);
    }

    public int getStudentIdByUserId(int userId) throws SQLException {
        return getIdByUserIdFromTable("students", userId);
    }

    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }
}
