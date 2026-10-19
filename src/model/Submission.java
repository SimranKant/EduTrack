package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a student file submission. Implements Serializable for audit backups.
 */
public class Submission implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private int assignmentId;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
    private String filePath;
    private double penaltyApplied; // percentage, e.g. 12.0 for 12%
    private double finalMarks;
    private boolean overrideApplied;

    public Submission() {}

    public Submission(int id, int studentId, int assignmentId, LocalDateTime submittedAt,
                      SubmissionStatus status, String filePath, double penaltyApplied,
                      double finalMarks, boolean overrideApplied) {
        this.id = id;
        this.studentId = studentId;
        this.assignmentId = assignmentId;
        this.submittedAt = submittedAt;
        this.status = status;
        this.filePath = filePath;
        this.penaltyApplied = penaltyApplied;
        this.finalMarks = finalMarks;
        this.overrideApplied = overrideApplied;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getAssignmentId() { return assignmentId; }
    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public double getPenaltyApplied() { return penaltyApplied; }
    public void setPenaltyApplied(double penaltyApplied) { this.penaltyApplied = penaltyApplied; }

    public double getFinalMarks() { return finalMarks; }
    public void setFinalMarks(double finalMarks) { this.finalMarks = finalMarks; }

    public boolean isOverrideApplied() { return overrideApplied; }
    public void setOverrideApplied(boolean overrideApplied) { this.overrideApplied = overrideApplied; }
}
