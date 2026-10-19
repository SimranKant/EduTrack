package ui;

import exceptions.InvalidFileFormatException;
import exceptions.LateSubmissionException;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Assignment;
import model.Student;
import model.SubmissionStatus;
import service.LatePenaltyCalculator;
import service.SubmissionService;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Pure Java Modal Dialog for Submission Upload with live SP-21 penalty evaluation (No FXML/XML required).
 */
public class SubmissionUploadView {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final SubmissionService submissionService = new SubmissionService();

    public static void showModal(Assignment assignment, Runnable onSuccess) {
        if (assignment == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Submit Assignment - " + assignment.getTitle());

        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8fafc;");

        // Header
        Label header = new Label("Submit Coursework");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setTextFill(Color.web("#0f172a"));

        // Assignment Summary Card
        VBox summaryCard = new VBox(6);
        summaryCard.setPadding(new Insets(12));
        summaryCard.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 8;");

        Label titleLbl = new Label("Assignment: " + assignment.getTitle() + " (" + assignment.getCategory() + ")");
        titleLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));

        Label deadlineLbl = new Label("Due: " + assignment.getDeadline().format(FMT) + " | Weight: " + assignment.getWeight() + " pts");
        deadlineLbl.setFont(Font.font("Segoe UI", 12));
        deadlineLbl.setTextFill(Color.web("#475569"));
        summaryCard.getChildren().addAll(titleLbl, deadlineLbl);

        // Live SP-21 Penalty Evaluation Banner
        LocalDateTime now = LocalDateTime.now();
        SubmissionStatus projected = LatePenaltyCalculator.classifyStatus(assignment.getDeadline(), now);

        VBox penaltyCard = new VBox(6);
        penaltyCard.setPadding(new Insets(12));

        Label penaltyTitle = new Label();
        penaltyTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));

        Label penaltyDetail = new Label();
        penaltyDetail.setFont(Font.font("Segoe UI", 12));
        penaltyDetail.setWrapText(true);

        boolean cutoffExceeded = (projected == SubmissionStatus.REJECTED);

        if (projected == SubmissionStatus.REJECTED) {
            penaltyCard.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fca5a5; -fx-border-radius: 8; -fx-background-radius: 8;");
            penaltyTitle.setText("⛔  Submission Closed — SP-21 Hard Cutoff (>7 days)");
            penaltyTitle.setTextFill(Color.web("#b91c1c"));
            penaltyDetail.setText("The deadline was exceeded by more than 7 days. Submissions are no longer accepted.");
            penaltyDetail.setTextFill(Color.web("#991b1b"));
        } else if (projected == SubmissionStatus.ON_TIME && !now.isAfter(assignment.getDeadline())) {
            penaltyCard.setStyle("-fx-background-color: #ecfdf5; -fx-border-color: #6ee7b7; -fx-border-radius: 8; -fx-background-radius: 8;");
            penaltyTitle.setText("✓  On-Time Submission");
            penaltyTitle.setTextFill(Color.web("#047857"));
            penaltyDetail.setText("You are ahead of the deadline. No late penalty will be applied.");
            penaltyDetail.setTextFill(Color.web("#065f46"));
        } else if (projected == SubmissionStatus.ON_TIME && now.isAfter(assignment.getDeadline())) {
            // within grace period
            long hoursLate = ChronoUnit.HOURS.between(assignment.getDeadline(), now);
            penaltyCard.setStyle("-fx-background-color: #ecfdf5; -fx-border-color: #6ee7b7; -fx-border-radius: 8; -fx-background-radius: 8;");
            penaltyTitle.setText("✓  Within SP-21 Grace Period (0% Penalty) — " + hoursLate + "h late");
            penaltyTitle.setTextFill(Color.web("#047857"));
            penaltyDetail.setText("You are within the 3-hour grace window. No late deduction will occur.");
            penaltyDetail.setTextFill(Color.web("#065f46"));
        } else {
            // LATE
            long daysLate = LatePenaltyCalculator.computeDaysLate(assignment.getDeadline(), now);
            double penaltyPct = submissionService.previewSubmission(assignment.getId(), now).penaltyPercent();
            penaltyCard.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fcd34d; -fx-border-radius: 8; -fx-background-radius: 8;");
            penaltyTitle.setText("⚠  Late Submission — " + daysLate + " day(s) overdue");
            penaltyTitle.setTextFill(Color.web("#b45309"));
            penaltyDetail.setText(String.format(
                    "Estimated penalty: %.1f%% (SP-21: 3%%/day, cap 60%%). Score floor: 20%% of weight (%.1f pts).",
                    penaltyPct, assignment.getWeight() * 0.20));
            penaltyDetail.setTextFill(Color.web("#92400e"));
        }

        penaltyCard.getChildren().addAll(penaltyTitle, penaltyDetail);

        // File Chooser Row
        Label fileLabel = new Label("Select Submission File (.pdf, .zip, .java, .txt, .docx):");
        fileLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));

        HBox fileRow = new HBox(10);
        fileRow.setAlignment(Pos.CENTER_LEFT);

        TextField filePathField = new TextField();
        filePathField.setPromptText("No file selected...");
        filePathField.setEditable(false);
        HBox.setHgrow(filePathField, Priority.ALWAYS);

        Button browseBtn = new Button("Browse...");
        browseBtn.setStyle("-fx-background-color: #e2e8f0; -fx-font-weight: 600; " +
                "-fx-background-radius: 6; -fx-cursor: hand;");
        fileRow.getChildren().addAll(filePathField, browseBtn);

        final File[] selectedFile = {null};
        browseBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose Submission File");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    "Allowed Files (*.pdf, *.zip, *.java, *.txt, *.docx)",
                    "*.pdf", "*.zip", "*.java", "*.txt", "*.docx"));
            File f = chooser.showOpenDialog(stage);
            if (f != null) {
                selectedFile[0] = f;
                filePathField.setText(f.getAbsolutePath());
            }
        });

        ProgressBar progress = new ProgressBar(0);
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.setVisible(false);

        // Buttons
        HBox btnBox = new HBox(12);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #cbd5e1; -fx-text-fill: #334155; " +
                "-fx-background-radius: 6; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> stage.close());

        Button uploadBtn = new Button("Upload & Submit");
        uploadBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        uploadBtn.setDisable(cutoffExceeded);

        uploadBtn.setOnAction(e -> {
            if (selectedFile[0] == null) {
                new Alert(Alert.AlertType.WARNING, "Please choose a file to upload first.", ButtonType.OK).showAndWait();
                return;
            }
            Student current = Session.getStudent();
            if (current == null) {
                new Alert(Alert.AlertType.ERROR, "No active student session.", ButtonType.OK).showAndWait();
                return;
            }

            uploadBtn.setDisable(true);
            browseBtn.setDisable(true);
            progress.setVisible(true);
            progress.setProgress(ProgressBar.INDETERMINATE_PROGRESS);

            new Thread(() -> {
                try {
                    submissionService.submitFile(current.getId(), assignment.getId(), selectedFile[0]);
                    Platform.runLater(() -> {
                        if (onSuccess != null) onSuccess.run();
                        stage.close();
                        new Alert(Alert.AlertType.INFORMATION,
                                "Assignment submitted successfully!", ButtonType.OK).showAndWait();
                    });
                } catch (LateSubmissionException ex) {
                    Platform.runLater(() -> {
                        progress.setVisible(false);
                        uploadBtn.setDisable(false);
                        browseBtn.setDisable(false);
                        // Late but accepted — show penalty warning then close
                        if (onSuccess != null) onSuccess.run();
                        stage.close();
                        new Alert(Alert.AlertType.WARNING,
                                "Submitted with late penalty: " + ex.getMessage(), ButtonType.OK).showAndWait();
                    });
                } catch (InvalidFileFormatException ex) {
                    Platform.runLater(() -> {
                        progress.setVisible(false);
                        uploadBtn.setDisable(false);
                        browseBtn.setDisable(false);
                        new Alert(Alert.AlertType.ERROR, "Invalid file: " + ex.getMessage(), ButtonType.OK).showAndWait();
                    });
                } catch (IOException ex) {
                    Platform.runLater(() -> {
                        progress.setVisible(false);
                        uploadBtn.setDisable(false);
                        browseBtn.setDisable(false);
                        new Alert(Alert.AlertType.ERROR, "Upload error: " + ex.getMessage(), ButtonType.OK).showAndWait();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        progress.setVisible(false);
                        uploadBtn.setDisable(false);
                        browseBtn.setDisable(false);
                        new Alert(Alert.AlertType.ERROR, "An error occurred: " + ex.getMessage(), ButtonType.OK).showAndWait();
                    });
                }
            }).start();
        });

        btnBox.getChildren().addAll(cancelBtn, uploadBtn);
        root.getChildren().addAll(header, summaryCard, penaltyCard, fileLabel, fileRow, progress, btnBox);

        stage.setScene(new Scene(root, 580, 460));
        stage.showAndWait();
    }
}
