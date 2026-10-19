package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
import model.Submission;
import model.SubmissionStatus;
import service.SubmissionService;

import java.util.List;

/**
 * Pure Java Grade Report & Analytics View (No FXML/XML required).
 */
public class GradeReportView {

    private static final SubmissionService submissionService = new SubmissionService();

    public static void show(Assignment assignment) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        String assignTitle = (assignment != null) ? assignment.getTitle() : "All";
        stage.setTitle("Performance Report — " + assignTitle);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Header Bar
        VBox topBox = new VBox(6);
        topBox.setPadding(new Insets(20));
        topBox.setStyle("-fx-background-color: #0f172a;");

        Label title = new Label("Coursework Evaluation & Statistics");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Label sub = new Label(assignment != null
                ? "Assignment: " + assignment.getTitle() + "  |  Category: " + assignment.getCategory()
                : "Comprehensive Class Submissions Report");
        sub.setFont(Font.font("Segoe UI", 12));
        sub.setTextFill(Color.web("#94a3b8"));
        topBox.getChildren().addAll(title, sub);
        root.setTop(topBox);

        // Fetch submissions
        List<Submission> subs = (assignment != null)
                ? submissionService.getSubmissionsForAssignment(assignment.getId())
                : submissionService.getSubmissionDao().findAll();

        // Stats
        long total   = subs.size();
        long onTime  = subs.stream().filter(s -> s.getStatus() == SubmissionStatus.ON_TIME).count();
        long late    = subs.stream().filter(s -> s.getStatus() == SubmissionStatus.LATE).count();
        long rejected= subs.stream().filter(s -> s.getStatus() == SubmissionStatus.REJECTED).count();
        long override= subs.stream().filter(Submission::isOverrideApplied).count();

        double avgMarks = subs.stream()
                .mapToDouble(Submission::getFinalMarks)
                .average()
                .orElse(0.0);

        double avgPenalty = subs.stream()
                .mapToDouble(Submission::getPenaltyApplied)
                .average()
                .orElse(0.0);

        // Metric Cards Row
        HBox cardsRow = new HBox(10);
        cardsRow.getChildren().addAll(
                buildCard("Total",        String.valueOf(total),                   "#2563eb"),
                buildCard("On Time",      String.valueOf(onTime),                  "#10b981"),
                buildCard("Late",         String.valueOf(late),                    "#f59e0b"),
                buildCard("Rejected",     String.valueOf(rejected),                "#ef4444"),
                buildCard("Avg Marks",    String.format("%.1f pts", avgMarks),    "#0284c7"),
                buildCard("Avg Penalty",  String.format("%.1f%%", avgPenalty),    "#7c3aed")
        );
        cardsRow.setPadding(new Insets(0, 0, 8, 0));

        // Overrides badge if any
        if (override > 0) {
            cardsRow.getChildren().add(buildCard("Overrides", String.valueOf(override), "#d97706"));
        }

        // Submissions Table
        TableView<Submission> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Submission, String> idCol = col("Sub #", d -> String.valueOf(d.getId()), 55);
        TableColumn<Submission, String> stuCol = col("Student ID", d -> "Stu #" + d.getStudentId(), 80);
        TableColumn<Submission, String> penCol = col("Penalty %", d -> String.format("%.1f%%", d.getPenaltyApplied()), 80);
        TableColumn<Submission, String> marksCol = col("Final Marks", d -> String.format("%.1f", d.getFinalMarks()), 95);
        TableColumn<Submission, String> statusCol = col("Status", d -> d.getStatus().name(), 90);
        TableColumn<Submission, String> overrideCol = col("Override", d -> d.isOverrideApplied() ? "✔ Yes" : "No", 80);
        TableColumn<Submission, String> fileCol = col("File", d -> d.getFilePath() != null ? "✔ Uploaded" : "-", 100);

        table.getColumns().addAll(idCol, stuCol, penCol, marksCol, statusCol, overrideCol, fileCol);
        table.setItems(FXCollections.observableArrayList(subs));

        VBox centerBox = new VBox(12);
        centerBox.setPadding(new Insets(20));
        centerBox.getChildren().addAll(cardsRow, table);
        root.setCenter(centerBox);

        // Close Button
        HBox bottomBox = new HBox();
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(10, 20, 16, 20));
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #cbd5e1; -fx-text-fill: #334155; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 24;");
        closeBtn.setOnAction(e -> stage.close());
        bottomBox.getChildren().add(closeBtn);
        root.setBottom(bottomBox);

        stage.setScene(new Scene(root, 860, 540));
        stage.showAndWait();
    }

    private static VBox buildCard(String label, String value, String colorHex) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                "-fx-border-color: #e2e8f0; -fx-border-radius: 8;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label valLbl = new Label(value);
        valLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        valLbl.setTextFill(Color.web(colorHex));

        Label nameLbl = new Label(label);
        nameLbl.setFont(Font.font("Segoe UI", 11));
        nameLbl.setTextFill(Color.web("#64748b"));

        card.getChildren().addAll(valLbl, nameLbl);
        return card;
    }

    @FunctionalInterface
    private interface Extractor { String get(Submission s); }

    private static TableColumn<Submission, String> col(String name, Extractor ex, double width) {
        TableColumn<Submission, String> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleStringProperty(ex.get(d.getValue())));
        c.setPrefWidth(width);
        return c;
    }
}
