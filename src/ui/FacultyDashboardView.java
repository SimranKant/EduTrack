package ui;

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
import dao.SubjectDao;
import model.Assignment;
import model.Faculty;
import model.Subject;
import model.Submission;
import service.AssignmentService;
import service.LatePenaltyCalculator;
import service.SubmissionService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Pure Java Faculty Dashboard View (No FXML/XML required).
 */
public class FacultyDashboardView {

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
        topBar.setStyle("-fx-background-color: #0f172a;");

        Label appTitle = new Label("Faculty Portal");
        appTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Faculty faculty = Session.getFaculty();
        String facultyInfo = (faculty != null)
                ? faculty.getName() + " (" + faculty.getDepartment() + ")"
                : "Faculty";

        Label userBadge = new Label("Logged in as: " + facultyInfo);
        userBadge.setFont(Font.font("Segoe UI", 13));
        userBadge.setTextFill(Color.web("#94a3b8"));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 14;");
        logoutBtn.setOnAction(e -> ViewNavigator.logout());

        topBar.getChildren().addAll(appTitle, spacer, userBadge, logoutBtn);
        root.setTop(topBar);

        // SplitPane: Left = Assignment Management, Right = Submissions Review
        SplitPane splitPane = new SplitPane();
        splitPane.setStyle("-fx-box-border: transparent;");

        // Left Pane (Assignments)
        VBox leftPane = new VBox(12);
        leftPane.setPadding(new Insets(18));
        leftPane.setMinWidth(320);
        leftPane.setMaxWidth(380);

        Label leftTitle = new Label("My Coursework");
        leftTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        leftTitle.setTextFill(Color.web("#1e293b"));

        // Subject Filter
        HBox subFilterBox = new HBox(8);
        subFilterBox.setAlignment(Pos.CENTER_LEFT);
        Label subLabel = new Label("Subject:");
        subLabel.setFont(Font.font("Segoe UI", 12));
        ComboBox<String> subjectFilter = new ComboBox<>();
        subjectFilter.setValue("All Subjects");
        subjectFilter.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(subjectFilter, Priority.ALWAYS);
        subFilterBox.getChildren().addAll(subLabel, subjectFilter);

        // Category Filter
        HBox catFilterBox = new HBox(8);
        catFilterBox.setAlignment(Pos.CENTER_LEFT);
        Label filterLabel = new Label("Category:");
        filterLabel.setFont(Font.font("Segoe UI", 12));

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("ALL", "QUIZ", "MAJOR");
        categoryFilter.setValue("ALL");
        categoryFilter.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(categoryFilter, Priority.ALWAYS);
        catFilterBox.getChildren().addAll(filterLabel, categoryFilter);

        ListView<Assignment> assignmentList = new ListView<>();
        VBox.setVgrow(assignmentList, Priority.ALWAYS);
        assignmentList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Assignment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String sub = (item.getSubjectName() != null && !item.getSubjectName().isEmpty())
                            ? "[" + item.getSubjectName() + "] "
                            : "";
                    setText(item.getTitle() + "\n" + sub + "(" + item.getCategory() + ") Due: " + item.getDeadline().format(FMT));
                }
            }
        });

        HBox leftActions = new HBox(8);
        Button newAssignBtn = new Button("+ New Assignment");
        newAssignBtn.setMaxWidth(Double.MAX_VALUE);
        newAssignBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8;");
        HBox.setHgrow(newAssignBtn, Priority.ALWAYS);

        Button gradeReportBtn = new Button("Report");
        gradeReportBtn.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 14;");

        leftActions.getChildren().addAll(newAssignBtn, gradeReportBtn);
        leftPane.getChildren().addAll(leftTitle, subFilterBox, catFilterBox, assignmentList, leftActions);

        // Right Pane (Submissions Table & Grading)
        VBox rightPane = new VBox(12);
        rightPane.setPadding(new Insets(18));

        HBox rightHeader = new HBox(12);
        rightHeader.setAlignment(Pos.CENTER_LEFT);

        VBox rightTitleBox = new VBox(4);
        Label rightTitle = new Label("Submissions Review");
        rightTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        rightTitle.setTextFill(Color.web("#1e293b"));

        Label rightSub = new Label("Select an assignment on the left to inspect student submissions");
        rightSub.setFont(Font.font("Segoe UI", 12));
        rightSub.setTextFill(Color.web("#64748b"));
        rightTitleBox.getChildren().addAll(rightTitle, rightSub);

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        Button overrideBtn = new Button("Override Penalty");
        overrideBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 14;");

        rightHeader.getChildren().addAll(rightTitleBox, rightSpacer, overrideBtn);

        // Submissions Table
        TableView<Submission> submissionTable = new TableView<>();
        submissionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(submissionTable, Priority.ALWAYS);

        TableColumn<Submission, String> subIdCol = new TableColumn<>("Sub #");
        subIdCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        subIdCol.setPrefWidth(50);

        TableColumn<Submission, String> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleStringProperty("Student #" + d.getValue().getStudentId()));
        studentCol.setPrefWidth(90);

        TableColumn<Submission, String> subDateCol = new TableColumn<>("Submitted At");
        subDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSubmittedAt() != null ? d.getValue().getSubmittedAt().format(FMT) : "-"));
        subDateCol.setPrefWidth(130);

        TableColumn<Submission, String> penCol = new TableColumn<>("Penalty %");
        penCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f%%", d.getValue().getPenaltyApplied())));
        penCol.setPrefWidth(85);

        TableColumn<Submission, String> marksCol = new TableColumn<>("Final Marks");
        marksCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f pts", d.getValue().getFinalMarks())));
        marksCol.setPrefWidth(95);

        TableColumn<Submission, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().name()));
        statusCol.setPrefWidth(90);

        TableColumn<Submission, String> overrideCol = new TableColumn<>("Override");
        overrideCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isOverrideApplied() ? "Yes (Waived)" : "No"));
        overrideCol.setPrefWidth(110);

        submissionTable.getColumns().addAll(subIdCol, studentCol, subDateCol, penCol, marksCol, statusCol, overrideCol);

        rightPane.getChildren().addAll(rightHeader, submissionTable);

        splitPane.getItems().addAll(leftPane, rightPane);
        root.setCenter(splitPane);

        // Populate Subject Filter
        Runnable refreshSubjectFilter = () -> {
            if (faculty == null) return;
            List<Subject> taughtSubjects = subjectDao.findByFacultyId(faculty.getId());
            String cur = subjectFilter.getValue();
            ObservableList<String> items = FXCollections.observableArrayList();
            items.add("All Subjects");
            for (Subject s : taughtSubjects) {
                items.add(s.getCode() + ": " + s.getName());
            }
            subjectFilter.setItems(items);
            if (cur != null && items.contains(cur)) {
                subjectFilter.setValue(cur);
            } else {
                subjectFilter.setValue("All Subjects");
            }
        };

        // Load assignments helper
        ObservableList<Assignment> assignmentsData = FXCollections.observableArrayList();
        Runnable loadAssignments = () -> {
            assignmentsData.clear();
            if (faculty == null) return;
            List<Assignment> list = assignmentService.getAssignmentsByFaculty(faculty.getId());

            String subVal = subjectFilter.getValue();
            if (subVal != null && !"All Subjects".equals(subVal)) {
                list = list.stream().filter(a -> a.getSubjectName() != null && a.getSubjectName().equals(subVal)).toList();
            }

            String cat = categoryFilter.getValue();
            if (!"ALL".equals(cat)) {
                list = list.stream().filter(a -> a.getCategory().name().equals(cat)).toList();
            }
            assignmentsData.addAll(list);
            assignmentList.setItems(assignmentsData);
        };

        // Load submissions helper
        Runnable loadSubmissions = () -> {
            Assignment selected = assignmentList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                submissionTable.getItems().clear();
                return;
            }
            List<Submission> subs = submissionService.getSubmissionsForAssignment(selected.getId());
            submissionTable.setItems(FXCollections.observableArrayList(subs));
        };

        refreshSubjectFilter.run();
        subjectFilter.setOnAction(e -> loadAssignments.run());
        categoryFilter.setOnAction(e -> loadAssignments.run());
        assignmentList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadSubmissions.run());

        newAssignBtn.setOnAction(e -> AssignmentFormView.showModal(() -> {
            refreshSubjectFilter.run();
            loadAssignments.run();
        }));

        gradeReportBtn.setOnAction(e -> {
            Assignment sel = assignmentList.getSelectionModel().getSelectedItem();
            GradeReportView.show(sel);
        });

        overrideBtn.setOnAction(e -> {
            Submission sel = submissionTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                new Alert(Alert.AlertType.WARNING, "Select a submission to override penalty.", ButtonType.OK).showAndWait();
                return;
            }
            if (sel.isOverrideApplied()) {
                new Alert(Alert.AlertType.ERROR, "SP-21 Violation: One-time override has already been used for this submission.", ButtonType.OK).showAndWait();
                return;
            }

            Dialog<Boolean> dialog = new Dialog<>();
            dialog.setTitle("SP-21 Penalty Override");
            dialog.setHeaderText("Override Penalty for Submission #" + sel.getId() + "\n(Current Penalty: " + sel.getPenaltyApplied() + "%)");

            ButtonType submitType = new ButtonType("Apply Override", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(submitType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextArea reasonArea = new TextArea();
            reasonArea.setPromptText("Enter mandatory justification reason (medical, official excused absence)...");
            reasonArea.setPrefRowCount(3);

            grid.add(new Label("Reason:"), 0, 0);
            grid.add(reasonArea, 1, 0);

            dialog.getDialogPane().setContent(grid);
            dialog.setResultConverter(btn -> {
                if (btn == submitType) {
                    try {
                        String reason = reasonArea.getText().trim();
                        if (reason.isEmpty()) {
                            new Alert(Alert.AlertType.ERROR, "Justification reason is mandatory under SP-21 policy.", ButtonType.OK).showAndWait();
                            return false;
                        }
                        submissionService.overridePenalty(sel.getId(), faculty.getId(), reason);
                        return true;
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage(), ButtonType.OK).showAndWait();
                        return false;
                    }
                }
                return false;
            });

            Optional<Boolean> result = dialog.showAndWait();
            if (result.isPresent() && result.get()) {
                loadSubmissions.run();
                new Alert(Alert.AlertType.INFORMATION, "Override applied! Penalty waived to 0%.", ButtonType.OK).showAndWait();
            }
        });

        // Initial Load
        loadAssignments.run();

        return new Scene(root, 1050, 680);
    }
}
