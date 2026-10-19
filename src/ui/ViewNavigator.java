package ui;

import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Centralized navigation manager that switches views on the primary Stage without FXML.
 */
public class ViewNavigator {

    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void showLogin() {
        primaryStage.setTitle("Digital Assignment Tracker - Login");
        primaryStage.setScene(LoginView.buildScene());
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void showStudentDashboard() {
        primaryStage.setTitle("Digital Assignment Tracker - Student Dashboard");
        primaryStage.setScene(StudentDashboardView.buildScene());
        primaryStage.centerOnScreen();
    }

    public static void showFacultyDashboard() {
        primaryStage.setTitle("Digital Assignment Tracker - Faculty Dashboard");
        primaryStage.setScene(FacultyDashboardView.buildScene());
        primaryStage.centerOnScreen();
    }

    public static void showAdminDashboard() {
        primaryStage.setTitle("Digital Assignment Tracker - Admin Dashboard");
        primaryStage.setScene(AdminDashboardView.buildScene());
        primaryStage.centerOnScreen();
    }

    public static void logout() {
        Session.clear();
        showLogin();
    }
}
