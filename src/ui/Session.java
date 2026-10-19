package ui;

import model.Faculty;
import model.Student;
import model.User;

/**
 * Holds active logged-in user session.
 */
public class Session {

    private static User currentUser;
    private static Student currentStudent;
    private static Faculty currentFaculty;

    public static User getUser() { return currentUser; }
    public static Student getStudent() { return currentStudent; }
    public static Faculty getFaculty() { return currentFaculty; }

    public static void setSession(User user, Student student, Faculty faculty) {
        currentUser = user;
        currentStudent = student;
        currentFaculty = faculty;
    }

    public static void clear() {
        currentUser = null;
        currentStudent = null;
        currentFaculty = null;
    }
}
