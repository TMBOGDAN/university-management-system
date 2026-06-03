package actions;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import main.DatabaseManager;
import main.Logger;
import model.Discipline;
import model.Grade;
import model.Student;
import model.Teacher;
import model.User;

public class Actions {

    private final DatabaseManager db;
    private final User currentUser;
    private final Scanner scanner;

    public Actions(DatabaseManager db, User currentUser, Scanner scanner) {
        this.db = db;
        this.currentUser = currentUser;
        this.scanner = scanner;
    }

    public List<String> getAvailableActions() {
        if (currentUser.isAdmin()) {
            return Arrays.asList(
                    "Add a new student",
                    "Add a new teacher",
                    "View all students",
                    "View all teachers",
                    "Delete a student"
            );
        }

        if (currentUser.isTeacher()) {
            return Arrays.asList(
                    "Assign a grade to a student",
                    "Modify a student's grade",
                    "Delete a student's grade"
            );
        }

        if (currentUser.isStudent()) {
            return Collections.singletonList("View my grades");
        }

        return Collections.emptyList();
    }

    public void executeAction(int choice) throws Exception {
        if (currentUser.isAdmin()) {
            executeAdminAction(choice);
            return;
        }

        if (currentUser.isTeacher()) {
            executeTeacherAction(choice);
            return;
        }

        if (currentUser.isStudent()) {
            executeStudentAction(choice);
            return;
        }

        throw new IllegalArgumentException("Invalid role.");
    }

    private void executeAdminAction(int choice) throws Exception {
        switch (choice) {
            case 1:
                Logger.logAction("add_student");
                AdminCreateStudent();
                break;
            case 2:
                Logger.logAction("add_teacher");
                AdminCreateTeacher();
                break;
            case 3:
                Logger.logAction("view_students");
                AdminViewStudents();
                break;
            case 4:
                Logger.logAction("view_teachers");
                AdminViewTeachers();
                break;
            case 5:
                Logger.logAction("delete_student");
                AdminDeleteStudent();
                break;
            default:
                throw new IllegalArgumentException("Invalid choice");
        }
    }

    private void executeTeacherAction(int choice) throws Exception {
        switch (choice) {
            case 1:
                Logger.logAction("assign_grade");
                TeacherAssignGrade();
                break;
            case 2:
                Logger.logAction("update_grade");
                TeacherModifyGrade();
                break;
            case 3:
                Logger.logAction("delete_grade");
                TeacherDeleteGrade();
                break;
            default:
                throw new IllegalArgumentException("Invalid choice");
        }
    }

    private void executeStudentAction(int choice) throws Exception {
        if (choice == 1) {
            Logger.logAction("view_grades");
            StudentViewGrades();
            return;
        }

        throw new IllegalArgumentException("Invalid choice");
    }

    private int readNumber(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine());
    }

    private boolean invalidChoice(int choice, int size, String entityName) {
        if (choice < 1 || choice > size) {
            System.out.println("Invalid " + entityName + " selection.");
            return true;
        }

        return false;
    }

    private void AdminCreateStudent() throws Exception {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        db.createStudent(new Student(name, email), password);
        System.out.println("Student added successfully.");
    }

    private void AdminCreateTeacher() throws Exception {
        System.out.print("Enter teacher name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        System.out.print("Enter title (optional): ");
        String title = scanner.nextLine();

        db.createTeacher(new Teacher(name, email, title), password);
        System.out.println("Teacher added successfully.");
    }

    private void AdminViewStudents() throws Exception {
        List<Student> students = db.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("\n========== ALL STUDENTS ==========");
        for (Student student : students) {
            System.out.println("ID: " + student.getStudentId() +
                    " | Name: " + student.getName() +
                    " | Email: " + student.getEmail());
        }
    }

    private void AdminViewTeachers() throws Exception {
        List<Teacher> teachers = db.getAllTeachers();

        if (teachers.isEmpty()) {
            System.out.println("No teachers found.");
            return;
        }

        System.out.println("\n========== ALL TEACHERS ==========");
        for (Teacher teacher : teachers) {
            System.out.println("ID: " + teacher.getTeacherId() +
                    " | Name: " + teacher.getName() +
                    " | Email: " + teacher.getEmail() +
                    " | Title: " + teacher.getTitle());
        }
    }

    private void AdminDeleteStudent() throws Exception {
        List<Student> students = db.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("\nAvailable Students:");
        for (int i = 0; i < students.size(); i++) {
            System.out.println((i + 1) + ". " + students.get(i).getName());
        }

        int studentChoice = readNumber("Select student to delete (number): ");
        if (invalidChoice(studentChoice, students.size(), "student")) {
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
        System.out.println("Student deleted successfully.");
    }

    private void TeacherAssignGrade() throws Exception {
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

        int studentChoice = readNumber("Select student (number): ");
        if (invalidChoice(studentChoice, students.size(), "student")) {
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
            System.out.println((i + 1) + ". " + disciplines.get(i).getName());
        }

        int disciplineChoice = readNumber("Select discipline (number): ");
        if (invalidChoice(disciplineChoice, disciplines.size(), "discipline")) {
            return;
        }

        Discipline discipline = disciplines.get(disciplineChoice - 1);
        int gradeValue = readNumber("Enter grade value (1-10): ");

        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine();

        db.assignGrade(student.getStudentId(), teacherId, discipline.getDisciplineId(), gradeValue, description);
        System.out.println("Grade assigned successfully to " + student.getName() +
                " for " + discipline.getName());
    }

    private void TeacherModifyGrade() throws Exception {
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
            Grade grade = grades.get(i);
            System.out.println((i + 1) + ". Grade ID: " + grade.getId() +
                    " | Student: " + grade.getPersonName() +
                    " | Discipline: " + grade.getDisciplineName() +
                    " | Value: " + grade.getValue());
        }

        int gradeChoice = readNumber("Select grade to modify (number): ");
        if (invalidChoice(gradeChoice, grades.size(), "grade")) {
            return;
        }

        Grade grade = grades.get(gradeChoice - 1);
        int newValue = readNumber("Enter new grade value (1-10): ");

        db.updateGrade(grade.getId(), newValue);
        System.out.println("Grade modified successfully.");
    }

    private void TeacherDeleteGrade() throws Exception {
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
            Grade grade = grades.get(i);
            System.out.println((i + 1) + ". Grade ID: " + grade.getId() +
                    " | Student: " + grade.getPersonName() +
                    " | Discipline: " + grade.getDisciplineName() +
                    " | Value: " + grade.getValue());
        }

        int gradeChoice = readNumber("Select grade to delete (number): ");
        if (invalidChoice(gradeChoice, grades.size(), "grade")) {
            return;
        }

        Grade grade = grades.get(gradeChoice - 1);

        System.out.print("Are you sure you want to delete this grade? (yes/no): ");
        String confirm = scanner.nextLine();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        db.deleteGrade(grade.getId());
        System.out.println("Grade deleted successfully.");
    }

    private void StudentViewGrades() throws Exception {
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
        for (Grade grade : grades) {
            System.out.println("Teacher: " + grade.getPersonName() +
                    " | Discipline: " + grade.getDisciplineName() +
                    " | Grade: " + grade.getValue());
            sum += grade.getValue();
        }

        System.out.printf("Average: %.2f%n", sum / grades.size());
    }
}
