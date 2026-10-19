package ui;

import dao.FacultyDao;
import dao.StudentDao;
import dao.SubjectDao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Faculty;
import model.Student;
import model.Subject;
import model.User;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * Pure Java Admin Dashboard View (No FXML/XML required).
 * Manages students, faculty, subjects, and course enrollment mappings.
 */
public class AdminDashboardView {

    private static final StudentDao studentDao = new StudentDao();
    private static final FacultyDao facultyDao = new FacultyDao();
    private static final SubjectDao subjectDao = new SubjectDao();

    public static Scene buildScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Top Navigation Bar
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle("-fx-background-color: #475569;");

        Label appTitle = new Label("System Administration Portal");
        appTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userBadge = new Label("Logged in as: Administrator");
        userBadge.setFont(Font.font("Segoe UI", 13));
        userBadge.setTextFill(Color.web("#e2e8f0"));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 14;");
        logoutBtn.setOnAction(e -> ViewNavigator.logout());

        topBar.getChildren().addAll(appTitle, spacer, userBadge, logoutBtn);
        root.setTop(topBar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
                new Tab("Students Management", buildStudentsTab()),
                new Tab("Faculty Management",  buildFacultyTab()),
                new Tab("Subjects & Enrollments", buildEnrollmentTab())
        );
        root.setCenter(tabPane);

        return new Scene(root, 1080, 700);
    }

    // ──────────────────────────────────────── STUDENTS TAB ────────────────────────────────────────

    private static Node buildStudentsTab() {
        HBox layout = new HBox(20);
        layout.setPadding(new Insets(20));

        // Left: Table
        VBox tableBox = new VBox(10);
        HBox.setHgrow(tableBox, Priority.ALWAYS);

        Label tableTitle = new Label("Registered Students");
        tableTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

        TableView<Student> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getColumns().addAll(
                strCol("ID",          s -> String.valueOf(s.getId()), 50),
                strCol("Name",        Student::getName,               160),
                strCol("Roll Number", Student::getRollNumber,         130),
                strCol("Email",       Student::getEmail,              200)
        );

        ObservableList<Student> studentsData = FXCollections.observableArrayList();
        table.setItems(studentsData);
        Runnable loadStudents = () -> { studentsData.clear(); studentsData.addAll(studentDao.findAll()); };
        loadStudents.run();
        tableBox.getChildren().addAll(tableTitle, table);

        // Right: Registration Form
        VBox formBox = form("Register New Student");

        TextField nameFld  = field("Full Name");
        TextField rollFld  = field("Roll Number (e.g. CS2026-001)");
        TextField emailFld = field("Email Address");
        TextField userFld  = field("Username");
        PasswordField passFld = new PasswordField(); passFld.setPromptText("Password");

        Button regBtn = actionButton("Register Student", "#2563eb");
        regBtn.setOnAction(e -> {
            String name  = nameFld.getText().trim();
            String roll  = rollFld.getText().trim();
            String email = emailFld.getText().trim();
            String user  = userFld.getText().trim();
            String pass  = passFld.getText();

            if (name.isEmpty() || roll.isEmpty() || email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                warn("All fields are required."); return;
            }
            try {
                Student s = new Student(0, name, email, roll);
                Student saved = studentDao.save(s);
                String hash = DBConnection.hashPassword(pass);
                createUser(user, hash, "STUDENT", saved.getId());

                nameFld.clear(); rollFld.clear(); emailFld.clear(); userFld.clear(); passFld.clear();
                loadStudents.run();
                info("Student registered successfully!");
            } catch (Exception ex) {
                error("Registration failed: " + ex.getMessage());
            }
        });

        formBox.getChildren().addAll(
                new Label("Full Name:"), nameFld,
                new Label("Roll Number:"), rollFld,
                new Label("Email:"), emailFld,
                new Label("Username:"), userFld,
                new Label("Password:"), passFld,
                regBtn);

        layout.getChildren().addAll(tableBox, formBox);
        return layout;
    }

    // ──────────────────────────────────────── FACULTY TAB ────────────────────────────────────────

    private static Node buildFacultyTab() {
        HBox layout = new HBox(20);
        layout.setPadding(new Insets(20));

        // Left: Table
        VBox tableBox = new VBox(10);
        HBox.setHgrow(tableBox, Priority.ALWAYS);

        Label tableTitle = new Label("Registered Faculty");
        tableTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

        TableView<Faculty> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getColumns().addAll(
                strCol("ID",         f -> String.valueOf(f.getId()), 50),
                strCol("Name",       Faculty::getName,               160),
                strCol("Department", Faculty::getDepartment,         160),
                strCol("Email",      Faculty::getEmail,              200)
        );

        ObservableList<Faculty> facultyData = FXCollections.observableArrayList();
        table.setItems(facultyData);
        Runnable loadFaculty = () -> { facultyData.clear(); facultyData.addAll(facultyDao.findAll()); };
        loadFaculty.run();
        tableBox.getChildren().addAll(tableTitle, table);

        // Right: Registration Form
        VBox formBox = form("Register New Faculty");

        TextField nameFld  = field("Full Name");
        TextField deptFld  = field("Department (e.g. Computer Science)");
        TextField emailFld = field("Email Address");
        TextField userFld  = field("Username");
        PasswordField passFld = new PasswordField(); passFld.setPromptText("Password");

        Button regBtn = actionButton("Register Faculty", "#0f766e");
        regBtn.setOnAction(e -> {
            String name  = nameFld.getText().trim();
            String dept  = deptFld.getText().trim();
            String email = emailFld.getText().trim();
            String user  = userFld.getText().trim();
            String pass  = passFld.getText();

            if (name.isEmpty() || dept.isEmpty() || email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                warn("All fields are required."); return;
            }
            try {
                Faculty f = new Faculty(0, name, email, dept);
                Faculty saved = facultyDao.save(f);
                String hash = DBConnection.hashPassword(pass);
                createUser(user, hash, "FACULTY", saved.getId());

                nameFld.clear(); deptFld.clear(); emailFld.clear(); userFld.clear(); passFld.clear();
                loadFaculty.run();
                info("Faculty registered successfully!");
            } catch (Exception ex) {
                error("Registration failed: " + ex.getMessage());
            }
        });

        formBox.getChildren().addAll(
                new Label("Full Name:"), nameFld,
                new Label("Department:"), deptFld,
                new Label("Email:"), emailFld,
                new Label("Username:"), userFld,
                new Label("Password:"), passFld,
                regBtn);

        layout.getChildren().addAll(tableBox, formBox);
        return layout;
    }

    // ──────────────────────────────────────── ENROLLMENT TAB ─────────────────────────────────────

    private static Node buildEnrollmentTab() {
        // Root split layout: Left = Subject list, Right = Enrolled students panel
        HBox layout = new HBox(0);
        layout.setPadding(new Insets(0));

        // ── LEFT PANEL: Course Subjects Selection ─────────────────────
        VBox leftPanel = new VBox(0);
        leftPanel.setPrefWidth(330);
        leftPanel.setMinWidth(300);
        leftPanel.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        VBox leftHeaderBox = new VBox(8);
        leftHeaderBox.setPadding(new Insets(14, 16, 14, 16));
        leftHeaderBox.setStyle("-fx-background-color: #e2e8f0; -fx-border-color: #cbd5e1; -fx-border-width: 0 0 1 0;");

        HBox titleAndAddBox = new HBox(8);
        titleAndAddBox.setAlignment(Pos.CENTER_LEFT);

        VBox titleSubBox = new VBox(2);
        Label leftHeader = new Label("Course Subjects");
        leftHeader.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        leftHeader.setTextFill(Color.web("#1e293b"));

        Label leftSubtitle = new Label("Click a subject to manage enrollments");
        leftSubtitle.setFont(Font.font("Segoe UI", 11));
        leftSubtitle.setTextFill(Color.web("#64748b"));
        titleSubBox.getChildren().addAll(leftHeader, leftSubtitle);
        HBox.setHgrow(titleSubBox, Priority.ALWAYS);

        Button newSubjectBtn = new Button("+ New Subject");
        newSubjectBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-font-size: 11; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 5 10;");

        titleAndAddBox.getChildren().addAll(titleSubBox, newSubjectBtn);
        leftHeaderBox.getChildren().add(titleAndAddBox);

        ListView<Subject> subjectList = new ListView<>();
        VBox.setVgrow(subjectList, Priority.ALWAYS);
        subjectList.setStyle("-fx-background-color: #f8fafc; -fx-border-color: transparent;");
        subjectList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Subject item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    VBox card = new VBox(3);
                    card.setPadding(new Insets(6, 8, 6, 8));

                    Label codeLbl = new Label("📘 [" + item.getCode() + "] " + item.getName());
                    codeLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
                    codeLbl.setTextFill(Color.web("#1e3a8a"));

                    String instructor = (item.getFacultyName() != null && !item.getFacultyName().isEmpty())
                            ? "Instructor: Prof. " + item.getFacultyName()
                            : "Faculty ID: " + item.getFacultyId();
                    Label facultyLbl = new Label(instructor);
                    facultyLbl.setFont(Font.font("Segoe UI", 12));
                    facultyLbl.setTextFill(Color.web("#475569"));

                    card.getChildren().addAll(codeLbl, facultyLbl);
                    setGraphic(card);
                    setText(null);
                }
            }
        });

        leftPanel.getChildren().addAll(leftHeaderBox, subjectList);

        // ── RIGHT PANEL: Enrolled Students Detail ─────────────────────
        VBox rightPanel = new VBox(0);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        // Right Header
        HBox rightHeader = new HBox(12);
        rightHeader.setAlignment(Pos.CENTER_LEFT);
        rightHeader.setPadding(new Insets(14, 20, 14, 20));
        rightHeader.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-width: 0 0 1 0;");

        VBox rightTitleBox = new VBox(3);
        Label rightTitle = new Label("Enrolled Students");
        rightTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        rightTitle.setTextFill(Color.web("#0f172a"));

        Label rightSubtitle = new Label("← Select a subject on the left to see enrolled students");
        rightSubtitle.setFont(Font.font("Segoe UI", 12));
        rightSubtitle.setTextFill(Color.web("#64748b"));
        rightTitleBox.getChildren().addAll(rightTitle, rightSubtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label countBadge = new Label();
        countBadge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        countBadge.setPadding(new Insets(4, 10, 4, 10));
        countBadge.setStyle("-fx-background-color: #e0e7ff; -fx-text-fill: #3730a3; -fx-background-radius: 12;");
        countBadge.setVisible(false);

        rightHeader.getChildren().addAll(rightTitleBox, headerSpacer, countBadge);

        // Table of Enrolled Students
        TableView<Student> enrolledTable = new TableView<>();
        enrolledTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        enrolledTable.setPlaceholder(new Label("Select a subject from the left panel."));
        VBox.setVgrow(enrolledTable, Priority.ALWAYS);

        enrolledTable.getColumns().addAll(
                strCol("Roll Number", Student::getRollNumber, 130),
                strCol("Student Name", Student::getName, 200),
                strCol("Email Address", Student::getEmail, 230)
        );

        ObservableList<Student> enrolledData = FXCollections.observableArrayList();
        enrolledTable.setItems(enrolledData);

        // ── Bottom Action Controls ────────────────────────────────────
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        bottomBar.setPadding(new Insets(14, 20, 14, 20));
        bottomBar.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 1 0 0 0;");

        Label addPrompt = new Label("Enroll Student:");
        addPrompt.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        addPrompt.setTextFill(Color.web("#334155"));

        ComboBox<Student> studentCombo = new ComboBox<>();
        studentCombo.setPromptText("Select student to enroll in subject...");
        studentCombo.setPrefWidth(280);
        studentCombo.setDisable(true);

        Button enrollBtn = new Button("+ Enroll in Subject");
        enrollBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 16;");
        enrollBtn.setDisable(true);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        Button removeBtn = new Button("✕ Remove from Subject");
        removeBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 16;");
        removeBtn.setDisable(true);

        bottomBar.getChildren().addAll(addPrompt, studentCombo, enrollBtn, bottomSpacer, removeBtn);

        rightPanel.getChildren().addAll(rightHeader, enrolledTable, bottomBar);
        layout.getChildren().addAll(leftPanel, rightPanel);

        // ── Data Refresh Logic ────────────────────────────────────────
        Runnable refreshEnrolled = () -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            enrolledData.clear();
            studentCombo.setValue(null);
            studentCombo.setDisable(true);
            enrollBtn.setDisable(true);
            removeBtn.setDisable(true);

            if (sel == null) {
                rightTitle.setText("Enrolled Students");
                rightSubtitle.setText("← Select a subject on the left to see enrolled students");
                countBadge.setVisible(false);
                enrolledTable.setPlaceholder(new Label("Select a subject from the left panel."));
                return;
            }

            rightTitle.setText("[" + sel.getCode() + "] " + sel.getName() + " — Enrolled Students");
            String profStr = sel.getFacultyName() != null ? "Instructor: Prof. " + sel.getFacultyName() : "";
            rightSubtitle.setText(profStr);

            List<Student> enrolled = subjectDao.getEnrolledStudents(sel.getId());
            enrolledData.addAll(enrolled);

            countBadge.setText(enrolled.size() + " Enrolled");
            countBadge.setVisible(true);

            if (enrolled.isEmpty()) {
                enrolledTable.setPlaceholder(new Label("No students enrolled in this subject yet. Use the dropdown below to enroll."));
            }

            // Populate combo with students NOT yet enrolled in this subject
            List<Student> allStudents = studentDao.findAll();
            List<Student> notEnrolled = allStudents.stream()
                    .filter(s -> enrolled.stream().noneMatch(e -> e.getId() == s.getId()))
                    .toList();

            studentCombo.setItems(FXCollections.observableArrayList(notEnrolled));
            studentCombo.setDisable(notEnrolled.isEmpty());
            enrollBtn.setDisable(notEnrolled.isEmpty());
        };

        // Selection listeners
        subjectList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) ->
                refreshEnrolled.run());

        enrolledTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) ->
                removeBtn.setDisable(newV == null || subjectList.getSelectionModel().getSelectedItem() == null));

        // Enroll button action
        enrollBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            Student stu = studentCombo.getValue();
            if (sel == null || stu == null) return;
            try {
                subjectDao.enrollStudent(stu.getId(), sel.getId());
                refreshEnrolled.run();
                info("Enrolled " + stu.getName() + " into " + sel.getCode() + ": " + sel.getName() + " successfully!");
            } catch (Exception ex) {
                error("Enrollment failed: " + ex.getMessage());
            }
        });

        // Remove button action
        removeBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            Student stu = enrolledTable.getSelectionModel().getSelectedItem();
            if (sel == null || stu == null) return;
            try {
                subjectDao.unenrollStudent(stu.getId(), sel.getId());
                refreshEnrolled.run();
                info("Removed " + stu.getName() + " from " + sel.getCode() + ".");
            } catch (Exception ex) {
                error("Removal failed: " + ex.getMessage());
            }
        });

        // Initial load of subjects
        Runnable loadSubjects = () -> {
            Subject prev = subjectList.getSelectionModel().getSelectedItem();
            List<Subject> subjects = subjectDao.findAll();
            subjectList.setItems(FXCollections.observableArrayList(subjects));
            if (prev != null) {
                subjects.stream().filter(s -> s.getId() == prev.getId()).findFirst()
                        .ifPresent(s -> subjectList.getSelectionModel().select(s));
            } else if (!subjects.isEmpty()) {
                subjectList.getSelectionModel().selectFirst();
            }
        };
        loadSubjects.run();

        // New Subject Dialog
        newSubjectBtn.setOnAction(e -> {
            Dialog<Subject> dialog = new Dialog<>();
            dialog.setTitle("Create New Subject / Course");
            dialog.setHeaderText("Add an Academic Subject and assign it to a Faculty Instructor");

            ButtonType saveType = new ButtonType("Create Subject", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 20, 10, 10));

            TextField codeFld = new TextField();
            codeFld.setPromptText("e.g. CS201");

            TextField nameFld = new TextField();
            nameFld.setPromptText("e.g. Operating Systems");

            ComboBox<Faculty> facCombo = new ComboBox<>();
            facCombo.setItems(FXCollections.observableArrayList(facultyDao.findAll()));
            if (!facCombo.getItems().isEmpty()) {
                facCombo.setValue(facCombo.getItems().get(0));
            }
            facCombo.setPrefWidth(220);

            grid.add(new Label("Subject Code:"), 0, 0); grid.add(codeFld, 1, 0);
            grid.add(new Label("Subject Name:"), 0, 1); grid.add(nameFld, 1, 1);
            grid.add(new Label("Instructor:"),   0, 2); grid.add(facCombo, 1, 2);

            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(btn -> {
                if (btn == saveType) {
                    String code = codeFld.getText().trim();
                    String name = nameFld.getText().trim();
                    Faculty fac = facCombo.getValue();
                    if (code.isEmpty() || name.isEmpty() || fac == null) {
                        warn("All fields are required.");
                        return null;
                    }
                    return new Subject(0, code, name, fac.getId(), fac.getName());
                }
                return null;
            });

            dialog.showAndWait().ifPresent(newSub -> {
                try {
                    subjectDao.save(newSub);
                    loadSubjects.run();
                    info("Subject " + newSub.getCode() + " created successfully!");
                } catch (Exception ex) {
                    error("Failed to create subject: " + ex.getMessage());
                }
            });
        });

        return layout;
    }

    // ──────────────────────────────────────── HELPERS ─────────────────────────────────────────────

    /** Creates a user login account via direct SQL (no separate UserDao). */
    private static void createUser(String username, String hash, String role, int personId) {
        String sql = "INSERT INTO users (username, password_hash, role, person_id) VALUES (?, ?, ?, ?);";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, role);
            ps.setInt(4, personId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to create user login: " + ex.getMessage(), ex);
        }
    }

    @FunctionalInterface private interface Getter<T> { String get(T t); }

    private static <T> TableColumn<T, String> strCol(String name, Getter<T> g, double w) {
        TableColumn<T, String> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleStringProperty(g.get(d.getValue())));
        c.setPrefWidth(w);
        return c;
    }

    private static VBox form(String title) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(18));
        box.setPrefWidth(320);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        Label lbl = new Label(title);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        box.getChildren().add(lbl);
        return box;
    }

    private static TextField field(String prompt) {
        TextField f = new TextField(); f.setPromptText(prompt); return f;
    }

    private static Button actionButton(String text, String color) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8;");
        return b;
    }

    private static void info(String msg)  { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
    private static void warn(String msg)  { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
    private static void error(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
}
