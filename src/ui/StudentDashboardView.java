package ui;

import dao.SubjectDao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Assignment;
import model.Student;
import model.Subject;
import model.Submission;
import model.SubmissionStatus;
import service.AssignmentService;
import service.LatePenaltyCalculator;
import service.SubmissionService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Pure Java Student Dashboard View (No FXML/XML required).
 * Displays coursework categorized and filtered subject-wise.
 */
public class StudentDashboardView {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final AssignmentService assignmentService = new AssignmentService();
    private static final SubmissionService submissionService = new SubmissionService();
    private static final SubjectDao subjectDao = new SubjectDao();

    public static Scene buildScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Top Navigation Bar
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle("-fx-background-color: #1e293b;");

        Label appTitle = new Label("Student Portal");
        appTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Student student = Session.getStudent();
        String studentInfo = (student != null)
                ? student.getName() + " (" + student.getRollNumber() + ")"
                : "Student";

        Label userBadge = new Label("Logged in as: " + studentInfo);
        userBadge.setFont(Font.font("Segoe UI", 13));
        userBadge.setTextFill(Color.web("#94a3b8"));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 14;");
        logoutBtn.setOnAction(e -> ViewNavigator.logout());

        topBar.getChildren().addAll(appTitle, spacer, userBadge, logoutBtn);
        root.setTop(topBar);

        // Center Content Area
        VBox content = new VBox(16);
        content.setPadding(new Insets(24));

        // Header & Actions Row
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label sectionTitle = new Label("My Coursework & Assignments");
        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        sectionTitle.setTextFill(Color.web("#0f172a"));

        Label sectionSubtitle = new Label("Showing coursework grouped and filtered by enrolled subjects");
        sectionSubtitle.setFont(Font.font("Segoe UI", 12));
        sectionSubtitle.setTextFill(Color.web("#64748b"));
        titleBox.getChildren().addAll(sectionTitle, sectionSubtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #334155; " +
                "-fx-font-weight: 600; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 16;");

        Button submitBtn = new Button("Submit Assignment");
        submitBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 18;");

        headerRow.getChildren().addAll(titleBox, headerSpacer, refreshBtn, submitBtn);

        // Subject Filter & Policy Bar Row
        HBox filterAndPolicyBar = new HBox(15);
        filterAndPolicyBar.setAlignment(Pos.CENTER_LEFT);

        // Subject Selector
        HBox subjectFilterBox = new HBox(8);
        subjectFilterBox.setAlignment(Pos.CENTER_LEFT);
        subjectFilterBox.setPadding(new Insets(6, 12, 6, 12));
        subjectFilterBox.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label filterLabel = new Label("Subject:");
        filterLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        filterLabel.setTextFill(Color.web("#334155"));

        ComboBox<String> subjectFilterCombo = new ComboBox<>();
        subjectFilterCombo.setPrefWidth(260);
        subjectFilterCombo.setValue("All Enrolled Subjects");
        subjectFilterBox.getChildren().addAll(filterLabel, subjectFilterCombo);

        // SP-21 Policy Banner
        HBox banner = new HBox(10);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(8, 14, 8, 14));
        banner.setStyle("-fx-background-color: #eff6ff; -fx-border-color: #bfdbfe; " +
                "-fx-border-radius: 6; -fx-background-radius: 6;");
        HBox.setHgrow(banner, Priority.ALWAYS);

        Label policyIcon = new Label("ℹ");
        policyIcon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        policyIcon.setTextFill(Color.web("#1d4ed8"));

        Label policyText = new Label("SP-21: 3h grace | 3%/day penalty | 60% max cap | 7d cutoff | 20% floor");
        policyText.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        policyText.setTextFill(Color.web("#1e40af"));
        banner.getChildren().addAll(policyIcon, policyText);

        filterAndPolicyBar.getChildren().addAll(subjectFilterBox, banner);

        // Assignments Table
        TableView<StudentDashboardRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<StudentDashboardRow, String> subjectCol = new TableColumn<>("Subject");
        subjectCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().assignment().getSubjectName() != null ? d.getValue().assignment().getSubjectName() : "General"));
        subjectCol.setPrefWidth(160);

        TableColumn<StudentDashboardRow, String> titleCol = new TableColumn<>("Assignment Title");
        titleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().assignment().getTitle()));
        titleCol.setPrefWidth(210);

        TableColumn<StudentDashboardRow, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().assignment().getCategory().name()));
        catCol.setPrefWidth(85);

        TableColumn<StudentDashboardRow, String> deadCol = new TableColumn<>("Deadline");
        deadCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().assignment().getDeadline().format(FMT)));
        deadCol.setPrefWidth(135);

        TableColumn<StudentDashboardRow, String> weightCol = new TableColumn<>("Max Weight");
        weightCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().assignment().getWeight() + " pts"));
        weightCol.setPrefWidth(90);

        TableColumn<StudentDashboardRow, String> statusCol = new TableColumn<>("Submission Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().statusText()));
        statusCol.setPrefWidth(210);

        TableColumn<StudentDashboardRow, String> marksCol = new TableColumn<>("Score / Penalty");
        marksCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().marksText()));
        marksCol.setPrefWidth(130);

        table.getColumns().addAll(subjectCol, titleCol, catCol, deadCol, weightCol, statusCol, marksCol);

        ObservableList<StudentDashboardRow> tableData = FXCollections.observableArrayList();
        table.setItems(tableData);

        // Master rows cache for subject filtering
        List<StudentDashboardRow> allRowsCache = new ArrayList<>();

        // Filtering helper
        Runnable applySubjectFilter = () -> {
            String selectedFilter = subjectFilterCombo.getValue();
            tableData.clear();
            if (selectedFilter == null || selectedFilter.equals("All Enrolled Subjects")) {
                tableData.addAll(allRowsCache);
            } else {
                for (StudentDashboardRow row : allRowsCache) {
                    String subName = row.assignment().getSubjectName();
                    if (subName != null && subName.equals(selectedFilter)) {
                        tableData.add(row);
                    }
                }
            }
        };

        // Load data helper
        Runnable loadData = () -> {
            allRowsCache.clear();
            Student current = Session.getStudent();
            if (current == null) return;

            // 1. Populate Subject Filter Combo with student's enrolled subjects
            List<Subject> enrolledSubjects = subjectDao.findEnrolledByStudentId(current.getId());
            String prevSelection = subjectFilterCombo.getValue();
            ObservableList<String> filterOptions = FXCollections.observableArrayList();
            filterOptions.add("All Enrolled Subjects");
            for (Subject s : enrolledSubjects) {
                filterOptions.add(s.getCode() + ": " + s.getName());
            }
            subjectFilterCombo.setItems(filterOptions);
            if (prevSelection != null && filterOptions.contains(prevSelection)) {
                subjectFilterCombo.setValue(prevSelection);
            } else {
                subjectFilterCombo.setValue("All Enrolled Subjects");
            }

            // 2. Fetch Assignments and Submissions
            List<Assignment> assignments = assignmentService.getAssignmentsForStudent(current.getId());
            List<Submission> submissions = submissionService.getSubmissionsForStudent(current.getId());
            Map<Integer, Submission> subMap = submissions.stream()
                    .collect(Collectors.toMap(Submission::getAssignmentId, s -> s, (a, b) -> a));

            LocalDateTime now = LocalDateTime.now();
            for (Assignment a : assignments) {
                Submission sub = subMap.get(a.getId());
                String statusText;
                String marksText;

                if (sub != null) {
                    if (sub.isOverrideApplied()) {
                        statusText = "Penalty Waived (Override)";
                        marksText = String.format("%.1f pts (Override)", sub.getFinalMarks());
                    } else if (sub.getStatus() == SubmissionStatus.ON_TIME) {
                        statusText = "Submitted On Time";
                        marksText = String.format("%.1f pts (0%% pen)", sub.getFinalMarks());
                    } else if (sub.getStatus() == SubmissionStatus.LATE) {
                        statusText = "Submitted Late (Penalty: " + sub.getPenaltyApplied() + "%)";
                        marksText = String.format("%.1f pts", sub.getFinalMarks());
                    } else {
                        statusText = "Rejected (> 7 days late)";
                        marksText = "0.0 pts";
                    }
                } else {
                    SubmissionStatus projected = LatePenaltyCalculator.classifyStatus(a.getDeadline(), now);
                    if (projected == SubmissionStatus.REJECTED) {
                        statusText = "Cutoff Passed (Closed)";
                    } else if (!now.isAfter(a.getDeadline())) {
                        statusText = "Pending Submission";
                    } else {
                        long hoursLate = ChronoUnit.HOURS.between(a.getDeadline(), now);
                        if (hoursLate <= 3) {
                            statusText = "In Grace Period (0% penalty)";
                        } else {
                            long daysLate = LatePenaltyCalculator.computeDaysLate(a.getDeadline(), now);
                            statusText = "Overdue (" + daysLate + " days late - " + Math.min(daysLate * 3, 60) + "% pen)";
                        }
                    }
                    marksText = "-";
                }

                allRowsCache.add(new StudentDashboardRow(a, sub, statusText, marksText));
            }

            applySubjectFilter.run();
        };

        subjectFilterCombo.setOnAction(e -> applySubjectFilter.run());
        refreshBtn.setOnAction(e -> loadData.run());
        submitBtn.setOnAction(e -> {
            StudentDashboardRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Please select an assignment from the table to submit.", ButtonType.OK);
                alert.showAndWait();
                return;
            }
            SubmissionUploadView.showModal(selected.assignment(), loadData);
        });

        // Initial load
        loadData.run();

        content.getChildren().addAll(headerRow, filterAndPolicyBar, table);
        root.setCenter(content);

        return new Scene(root, 1060, 660);
    }

    public record StudentDashboardRow(Assignment assignment, Submission submission, String statusText, String marksText) {}
}
