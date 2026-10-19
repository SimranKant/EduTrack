package ui;

import dao.SubjectDao;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Assignment;
import model.Category;
import model.Faculty;
import model.Subject;
import service.AssignmentService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Pure Java Modal Dialog for Coursework Creation (No FXML/XML required).
 * Allows faculty to designate which subject this assignment belongs to.
 */
public class AssignmentFormView {

    private static final AssignmentService assignmentService = new AssignmentService();
    private static final SubjectDao subjectDao = new SubjectDao();

    public static void showModal(Runnable onSuccess) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Create New Coursework / Assignment");

        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label header = new Label("New Assignment Details");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setTextFill(Color.web("#0f172a"));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        Faculty currentFaculty = Session.getFaculty();
        if (currentFaculty == null) {
            new Alert(Alert.AlertType.ERROR, "No faculty session found. Please log in again.", ButtonType.OK).showAndWait();
            stage.close();
            return;
        }
        int facultyId = currentFaculty.getId();

        // Subject selector
        ComboBox<Subject> subjectCombo = new ComboBox<>();
        List<Subject> taughtSubjects = subjectDao.findByFacultyId(facultyId);
        subjectCombo.getItems().addAll(taughtSubjects);
        if (!taughtSubjects.isEmpty()) {
            subjectCombo.setValue(taughtSubjects.get(0));
        }
        subjectCombo.setMaxWidth(Double.MAX_VALUE);

        TextField titleFld = new TextField();
        titleFld.setPromptText("e.g. Design Pattern Implementation");

        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter assignment instructions, guidelines, rubrics...");
        descArea.setPrefRowCount(3);

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(3));

        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 23);
        Spinner<Integer> minSpinner = new Spinner<>(0, 59, 59);
        HBox timeBox = new HBox(8, new Label("Hour:"), hourSpinner, new Label("Min:"), minSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Category> catCombo = new ComboBox<>();
        catCombo.getItems().addAll(Category.values());
        catCombo.setValue(Category.MAJOR);

        Spinner<Double> weightSpinner = new Spinner<>(5.0, 100.0, 20.0, 5.0);

        grid.add(new Label("Subject:"),      0, 0); grid.add(subjectCombo,  1, 0);
        grid.add(new Label("Title:"),        0, 1); grid.add(titleFld,      1, 1);
        grid.add(new Label("Description:"),  0, 2); grid.add(descArea,      1, 2);
        grid.add(new Label("Category:"),     0, 3); grid.add(catCombo,      1, 3);
        grid.add(new Label("Due Date:"),     0, 4); grid.add(datePicker,    1, 4);
        grid.add(new Label("Due Time:"),     0, 5); grid.add(timeBox,       1, 5);
        grid.add(new Label("Max Weight:"),   0, 6); grid.add(weightSpinner, 1, 6);

        // Buttons
        HBox btnBox = new HBox(12);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #cbd5e1; -fx-text-fill: #334155; -fx-background-radius: 6; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> stage.close());

        Button saveBtn = new Button("Publish Assignment");
        saveBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> {
            String title = titleFld.getText().trim();
            String desc  = descArea.getText().trim();
            LocalDate date = datePicker.getValue();
            Subject selectedSubject = subjectCombo.getValue();

            if (title.isEmpty() || date == null) {
                new Alert(Alert.AlertType.WARNING, "Title and due date are required.", ButtonType.OK).showAndWait();
                return;
            }

            if (!taughtSubjects.isEmpty() && selectedSubject == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a subject for this assignment.", ButtonType.OK).showAndWait();
                return;
            }

            int subjectId = (selectedSubject != null) ? selectedSubject.getId() : 0;
            LocalDateTime deadline = LocalDateTime.of(date, LocalTime.of(hourSpinner.getValue(), minSpinner.getValue()));

            Assignment a = new Assignment(0, facultyId, subjectId, title, desc, deadline, weightSpinner.getValue(), catCombo.getValue());
            try {
                assignmentService.saveAssignment(a);
                if (onSuccess != null) onSuccess.run();
                stage.close();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Failed to create assignment: " + ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        btnBox.getChildren().addAll(cancelBtn, saveBtn);
        root.getChildren().addAll(header, grid, btnBox);

        stage.setScene(new Scene(root, 540, 510));
        stage.showAndWait();
    }
}
