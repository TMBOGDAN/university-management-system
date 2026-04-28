package actions;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import main.DatabaseManager;
import model.User;

public class ActionsManager {
    private List<Action> actions;

    public ActionsManager(DatabaseManager db, User currentUser, Scanner scanner) {
        actions = new ArrayList<>();

        if (currentUser.isAdmin()) {
            actions.add(Actions.createAdminAddStudentAction(db, scanner));
            actions.add(Actions.createAdminAddTeacherAction(db, scanner));
            actions.add(Actions.createAdminViewStudentsAction(db, scanner));
            actions.add(Actions.createAdminViewTeachersAction(db, scanner));
            actions.add(Actions.createAdminDeleteStudentAction(db, scanner));
        } else if (currentUser.isTeacher()) {
            actions.add(Actions.createTeacherAssignGradeAction(db, currentUser, scanner));
            actions.add(Actions.createTeacherModifyGradeAction(db, currentUser, scanner));
            actions.add(Actions.createTeacherDeleteGradeAction(db, currentUser, scanner));
        } else if (currentUser.isStudent()) {
            actions.add(Actions.createStudentViewGradesAction(db, currentUser, scanner));
        }
    }

    public List<Action> getActions() {
        return actions;
    }
}
