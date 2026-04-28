package actions;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import main.DatabaseManager;
import main.Logger;
import model.Discipline;
import model.Grade;
import model.Student;
import model.User;

public class Actions {

    public static Action createAdminAddStudentAction(DatabaseManager db, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    System.out.print("Enter student name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();

                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();

                    Student student = new Student(name, email);
                    db.createStudent(student, password);

                    Logger.logAction("add_student");
                    System.out.println("Student added successfully.");

                } catch (SQLException e) {
                    System.err.println("Error adding student: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Add a new student";
            }
        };
    }

    public static Action createAdminAddTeacherAction(DatabaseManager db, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    System.out.print("Enter teacher name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();

                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();

                    db.createTeacher(name, email, password);

                    Logger.logAction("add_teacher");
                    System.out.println("Teacher added successfully.");

                } catch (SQLException e) {
                    System.err.println("Error adding teacher: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Add a new teacher";
            }
        };
    }

    public static Action createAdminViewStudentsAction(DatabaseManager db, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    List<Student> students = db.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("No students found.");
                        return;
                    }

                    System.out.println("\n========== ALL STUDENTS ==========");
                    for (Student s : students) {
                        System.out.println("ID: " + s.getStudentId() + " | Name: " + s.getName() +
                                         " | Email: " + s.getEmail());
                    }

                } catch (SQLException e) {
                    System.err.println("Error fetching students: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "View all students";
            }
        };
    }

    public static Action createAdminViewTeachersAction(DatabaseManager db, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    List<String> teachers = db.getAllTeachers();

                    if (teachers.isEmpty()) {
                        System.out.println("No teachers found.");
                        return;
                    }

                    System.out.println("\n========== ALL TEACHERS ==========");
                    for (int i = 0; i < teachers.size(); i++) {
                        System.out.println((i + 1) + ". " + teachers.get(i));
                    }

                } catch (SQLException e) {
                    System.err.println("Error fetching teachers: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "View all teachers";
            }
        };
    }

    public static Action createAdminDeleteStudentAction(DatabaseManager db, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    List<Student> students = db.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("No students found.");
                        return;
                    }

                    System.out.println("\nAvailable Students:");
                    for (int i = 0; i < students.size(); i++) {
                        System.out.println((i + 1) + ". " + students.get(i).getName());
                    }

                    System.out.print("Select student to delete (number): ");
                    int studentChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (studentChoice < 1 || studentChoice > students.size()) {
                        System.out.println("Invalid student selection.");
                        return;
                    }

                    Student student = students.get(studentChoice - 1);

                    System.out.print("Are you sure you want to delete " + student.getName() + "? (yes/no): ");
                    String confirm = scanner.nextLine();

                    if (!confirm.equalsIgnoreCase("yes")) {
                        System.out.println("Deletion cancelled.");
                        return;
                    }

                    db.deleteStudent(student.getStudentId());
                    Logger.logAction("delete_student");
                    System.out.println("Student deleted successfully.");

                } catch (SQLException e) {
                    System.err.println("Error deleting student: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Delete a student";
            }
        };
    }

    public static Action createTeacherAssignGradeAction(DatabaseManager db, User currentUser, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    int teacherId = db.getTeacherIdByUserId(currentUser.getId());

                    if (teacherId == -1) {
                        System.out.println("Could not find teacher profile.");
                        return;
                    }

                    List<Student> students = db.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("No students available.");
                        return;
                    }

                    System.out.println("\nAvailable Students:");
                    for (int i = 0; i < students.size(); i++) {
                        System.out.println((i + 1) + ". " + students.get(i).getName());
                    }

                    System.out.print("Select student (number): ");
                    int studentChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (studentChoice < 1 || studentChoice > students.size()) {
                        System.out.println("Invalid student selection.");
                        return;
                    }

                    Student student = students.get(studentChoice - 1);

                    List<Discipline> disciplines = db.getAllDisciplines();

                    if (disciplines.isEmpty()) {
                        System.out.println("No disciplines available.");
                        return;
                    }

                    System.out.println("\nAvailable Disciplines:");
                    for (int i = 0; i < disciplines.size(); i++) {
                        Discipline discipline = disciplines.get(i);
                        System.out.println((i + 1) + ". " + discipline.getName() +
                                " (" + discipline.getCode() + ")");
                    }

                    System.out.print("Select discipline (number): ");
                    int disciplineChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (disciplineChoice < 1 || disciplineChoice > disciplines.size()) {
                        System.out.println("Invalid discipline selection.");
                        return;
                    }

                    Discipline discipline = disciplines.get(disciplineChoice - 1);

                    System.out.print("Enter grade value (1-10): ");
                    int gradeValue = scanner.nextInt();
                    scanner.nextLine();

                    if (gradeValue < 1 || gradeValue > 10) {
                        System.out.println("Invalid grade value.");
                        return;
                    }

                    System.out.print("Enter description (optional): ");
                    String description = scanner.nextLine();

                    db.assignGrade(student.getStudentId(), teacherId, discipline.getDisciplineId(), gradeValue, description);

                    System.out.println("Grade assigned successfully to " + student.getName() +
                            " for " + discipline.getName());

                } catch (SQLException e) {
                    System.err.println("Error assigning grade: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Assign a grade to a student";
            }
        };
    }

    public static Action createTeacherModifyGradeAction(DatabaseManager db, User currentUser, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    int teacherId = db.getTeacherIdByUserId(currentUser.getId());

                    if (teacherId == -1) {
                        System.out.println("Could not find teacher profile.");
                        return;
                    }

                    List<Grade> grades = db.getTeacherGrades(teacherId);

                    if (grades.isEmpty()) {
                        System.out.println("You haven't assigned any grades yet.");
                        return;
                    }

                    System.out.println("\nYour assigned grades:");
                    for (int i = 0; i < grades.size(); i++) {
                        System.out.println((i + 1) + ". Grade ID: " + grades.get(i).getId() +
                                         " | Student: " + grades.get(i).getPersonName() +
                                         " | Discipline: " + grades.get(i).getDisciplineName() +
                                         " | Value: " + grades.get(i).getValue());
                    }

                    System.out.print("Select grade to modify (number): ");
                    int gradeChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (gradeChoice < 1 || gradeChoice > grades.size()) {
                        System.out.println("Invalid grade selection.");
                        return;
                    }

                    Grade gradeToModify = grades.get(gradeChoice - 1);

                    System.out.print("Enter new grade value (1-10): ");
                    int newValue = scanner.nextInt();
                    scanner.nextLine();

                    if (newValue < 1 || newValue > 10) {
                        System.out.println("Invalid grade value.");
                        return;
                    }

                    db.updateGrade(gradeToModify.getId(), newValue);

                    System.out.println("Grade modified successfully.");

                } catch (SQLException e) {
                    System.err.println("Error modifying grade: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Modify a student's grade";
            }
        };
    }

    public static Action createTeacherDeleteGradeAction(DatabaseManager db, User currentUser, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    int teacherId = db.getTeacherIdByUserId(currentUser.getId());

                    if (teacherId == -1) {
                        System.out.println("Could not find teacher profile.");
                        return;
                    }

                    List<Grade> grades = db.getTeacherGrades(teacherId);

                    if (grades.isEmpty()) {
                        System.out.println("You haven't assigned any grades yet.");
                        return;
                    }

                    System.out.println("\nYour assigned grades:");
                    for (int i = 0; i < grades.size(); i++) {
                        System.out.println((i + 1) + ". Grade ID: " + grades.get(i).getId() +
                                         " | Student: " + grades.get(i).getPersonName() +
                                         " | Discipline: " + grades.get(i).getDisciplineName() +
                                         " | Value: " + grades.get(i).getValue());
                    }

                    System.out.print("Select grade to delete (number): ");
                    int gradeChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (gradeChoice < 1 || gradeChoice > grades.size()) {
                        System.out.println("Invalid grade selection.");
                        return;
                    }

                    Grade gradeToDelete = grades.get(gradeChoice - 1);

                    System.out.print("Are you sure you want to delete this grade? (yes/no): ");
                    String confirm = scanner.nextLine();

                    if (!confirm.equalsIgnoreCase("yes")) {
                        System.out.println("Deletion cancelled.");
                        return;
                    }

                    db.deleteGrade(gradeToDelete.getId());

                    System.out.println("Grade deleted successfully.");

                } catch (SQLException e) {
                    System.err.println("Error deleting grade: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "Delete a student's grade";
            }
        };
    }

    public static Action createStudentViewGradesAction(DatabaseManager db, User currentUser, Scanner scanner) {
        return new Action() {
            @Override
            public void execute() {
                try {
                    int studentId = db.getStudentIdByUserId(currentUser.getId());

                    if (studentId == -1) {
                        System.out.println("Could not find student profile.");
                        return;
                    }

                    List<Grade> grades = db.getStudentGrades(studentId);

                    if (grades.isEmpty()) {
                        System.out.println("You don't have any grades yet.");
                        return;
                    }

                    System.out.println("\n========== YOUR GRADES ==========");
                    double sum = 0;
                    for (Grade g : grades) {
                        System.out.println("Teacher: " + g.getPersonName() +
                                         " | Discipline: " + g.getDisciplineName() +
                                         " | Grade: " + g.getValue() +
                                         " | Description: " + g.getDescription());
                        sum += g.getValue();
                    }

                    double average = sum / grades.size();
                    System.out.printf("Average: %.2f\n", average);

                } catch (SQLException e) {
                    System.err.println("Error fetching grades: " + e.getMessage());
                }
            }

            @Override
            public String getDescription() {
                return "View my grades";
            }
        };
    }
}
