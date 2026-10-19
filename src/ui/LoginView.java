package ui;

import dao.FacultyDao;
import dao.StudentDao;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Faculty;
import model.Student;
import model.User;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Pure Java Login View (No FXML/XML required).
 */
public class LoginView {

    public static Scene buildScene() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f8fafc;");

        // Card Container
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(440);
        card.setPadding(new Insets(35));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 14, 0, 0, 4);");

        // Header Labels
        Label titleLabel = new Label("Digital Assignment Tracker");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#0f172a"));

        Label subtitleLabel = new Label("Sign in to your account");
        subtitleLabel.setFont(Font.font("Segoe UI", 13));
        subtitleLabel.setTextFill(Color.web("#64748b"));

        // Error Label
        Label errorLabel = new Label();
        errorLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
        errorLabel.setTextFill(Color.web("#ef4444"));
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        // Form Fields
        VBox form = new VBox(12);
        form.setAlignment(Pos.CENTER_LEFT);

        Label userLabel = new Label("Username / ID");
        userLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        userLabel.setTextFill(Color.web("#334155"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("e.g. john_doe, prof_smith, admin");
        usernameField.setPrefHeight(38);
        usernameField.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 6; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 8;");

        Label passLabel = new Label("Password");
        passLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        passLabel.setTextFill(Color.web("#334155"));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(38);
        passwordField.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 6; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 8;");

        form.getChildren().addAll(userLabel, usernameField, passLabel, passwordField);

        // Sign In Button
        Button loginBtn = new Button("Sign In");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(40);
        loginBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        loginBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-background-radius: 6; -fx-cursor: hand;");

        // Credentials Helper Note (matches actual DB seed data — all passwords: pass123)
        VBox helperBox = new VBox(4);
        helperBox.setAlignment(Pos.CENTER);
        helperBox.setPadding(new Insets(10, 0, 0, 0));

        Label demoTitle = new Label("Default Test Credentials  (password: pass123)");
        demoTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        demoTitle.setTextFill(Color.web("#64748b"));

        Label demo1 = new Label("Students : carol   or   dave");
        demo1.setFont(Font.font("Segoe UI", 11));
        demo1.setTextFill(Color.web("#94a3b8"));

        Label demo2 = new Label("Faculty  : alice   or   bob");
        demo2.setFont(Font.font("Segoe UI", 11));
        demo2.setTextFill(Color.web("#94a3b8"));

        Label demo3 = new Label("Admin    : admin");
        demo3.setFont(Font.font("Segoe UI", 11));
        demo3.setTextFill(Color.web("#94a3b8"));

        helperBox.getChildren().addAll(demoTitle, demo1, demo2, demo3);

        // Event Handling
        loginBtn.setOnAction(e -> handleLogin(usernameField.getText().trim(), passwordField.getText(), errorLabel, loginBtn));
        passwordField.setOnAction(e -> loginBtn.fire());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        card.getChildren().addAll(titleLabel, subtitleLabel, errorLabel, form, loginBtn, helperBox);
        root.getChildren().add(card);

        return new Scene(root, 950, 620);
    }

    private static void handleLogin(String username, String password, Label errorLabel, Button loginBtn) {
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            errorLabel.setVisible(true);
            return;
        }

        loginBtn.setDisable(true);
        loginBtn.setText("Signing in...");
        errorLabel.setVisible(false);

        String hash = DBConnection.hashPassword(password);

        // Background authentication thread so UI does not freeze
        new Thread(() -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM users WHERE username = ? AND password_hash = ?;")) {
                ps.setString(1, username);
                ps.setString(2, hash);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        User user = new User(
                                rs.getInt("id"),
                                rs.getString("username"),
                                rs.getString("password_hash"),
                                rs.getString("role"),
                                rs.getInt("person_id")
                        );

                        Student student = null;
                        Faculty faculty = null;

                        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                            StudentDao sDao = new StudentDao();
                            Optional<Student> opt = sDao.findById(user.getPersonId());
                            if (opt.isPresent()) {
                                student = opt.get();
                            }
                        } else if ("FACULTY".equalsIgnoreCase(user.getRole())) {
                            FacultyDao fDao = new FacultyDao();
                            Optional<Faculty> opt = fDao.findById(user.getPersonId());
                            if (opt.isPresent()) {
                                faculty = opt.get();
                            }
                        }

                        Student finalStudent = student;
                        Faculty finalFaculty = faculty;

                        Platform.runLater(() -> {
                            Session.setSession(user, finalStudent, finalFaculty);

                            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                                ViewNavigator.showAdminDashboard();
                            } else if ("FACULTY".equalsIgnoreCase(user.getRole())) {
                                ViewNavigator.showFacultyDashboard();
                            } else if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                                ViewNavigator.showStudentDashboard();
                            }
                        });
                    } else {
                        Platform.runLater(() -> {
                            errorLabel.setText("Invalid username or password.");
                            errorLabel.setVisible(true);
                            loginBtn.setDisable(false);
                            loginBtn.setText("Sign In");
                        });
                    }
                }
            } catch (SQLException ex) {
                Platform.runLater(() -> {
                    errorLabel.setText("Database error: " + ex.getMessage());
                    errorLabel.setVisible(true);
                    loginBtn.setDisable(false);
                    loginBtn.setText("Sign In");
                });
            }
        }).start();
    }
}
