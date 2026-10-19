package service;

import dao.AssignmentDao;
import dao.OverrideDao;
import dao.SubmissionDao;
import exceptions.InvalidFileFormatException;
import exceptions.LateSubmissionException;
import model.Assignment;
import model.Submission;
import model.SubmissionStatus;
import util.FileArchiver;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class SubmissionService {

    private final SubmissionDao submissionDao = new SubmissionDao();
    private final AssignmentDao assignmentDao = new AssignmentDao();
    private final OverrideDao overrideDao = new OverrideDao();
    private final FileArchiver fileArchiver = new FileArchiver();
    private final LatePenaltyCalculator calculator = new LatePenaltyCalculator();

    public List<Submission> getSubmissionsForAssignment(int assignmentId) {
        return submissionDao.findByAssignmentId(assignmentId);
    }

    public List<Submission> getSubmissionsForStudent(int studentId) {
        return submissionDao.findByStudentId(studentId);
    }

    public Optional<Submission> getSubmissionById(int id) {
        return submissionDao.findById(id);
    }

    /**
     * Previews the evaluation status, penalty %, and expected marks for a submission.
     */
    public EvaluationResult previewSubmission(int assignmentId, LocalDateTime time) {
        Assignment assignment = assignmentDao.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        SubmissionStatus status = LatePenaltyCalculator.classifyStatus(assignment.getDeadline(), time);
        double penaltyPercent = 0.0;
        double finalMarks = 0.0;

        if (status == SubmissionStatus.ON_TIME) {
            penaltyPercent = 0.0;
            finalMarks = assignment.getWeight();
        } else if (status == SubmissionStatus.REJECTED) {
            penaltyPercent = 100.0;
            finalMarks = 0.0;
        } else {
            long daysLate = LatePenaltyCalculator.computeDaysLate(assignment.getDeadline(), time);
            penaltyPercent = calculator.calculatePenalty(daysLate, assignment.getWeight());
            finalMarks = LatePenaltyCalculator.computeFinalMarks(assignment.getWeight(), penaltyPercent);
        }

        return new EvaluationResult(status, penaltyPercent, finalMarks, assignment.getWeight());
    }

    /**
     * Submits a student file. Evaluates timeliness, applies penalty & floor,
     * stores file, persists record to DB, and writes an audit backup to disk.
     */
    public Submission submitFile(int studentId, int assignmentId, File file)
            throws InvalidFileFormatException, LateSubmissionException, IOException {

        Assignment assignment = assignmentDao.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        // 1. Save uploaded file to storage/uploads/
        String storedPath = fileArchiver.saveUploadedFile(file, studentId, assignmentId);

        // 2. Evaluate timeliness
        LocalDateTime now = LocalDateTime.now();
        EvaluationResult eval = previewSubmission(assignmentId, now);

        // 3. Persist submission
        Submission sub = new Submission();
        sub.setStudentId(studentId);
        sub.setAssignmentId(assignmentId);
        sub.setSubmittedAt(now);
        sub.setStatus(eval.status());
        sub.setFilePath(storedPath);
        sub.setPenaltyApplied(eval.penaltyPercent());
        sub.setFinalMarks(eval.finalMarks());
        sub.setOverrideApplied(false);

        sub = submissionDao.save(sub);

        // 4. File handling: Archive serialized object to storage/archive/
        try {
            fileArchiver.archiveSubmission(sub);
        } catch (Exception ignored) {}

        // 5. If LATE or REJECTED, throw checked LateSubmissionException for UI handling
        if (eval.status() != SubmissionStatus.ON_TIME) {
            throw new LateSubmissionException(
                    eval.status() == SubmissionStatus.REJECTED ? "Submission rejected: deadline exceeded by > 7 days."
                                                              : "Submission marked LATE with " + eval.penaltyPercent() + "% penalty.",
                    eval.penaltyPercent(),
                    eval.status()
            );
        }

        return sub;
    }

    /**
     * Applies a one-time penalty waiver (resetting marks to full weight).
     */
    public void overridePenalty(int submissionId, int facultyId, String reason) {
        Submission sub = submissionDao.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        Assignment assignment = assignmentDao.findById(sub.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));

        if (sub.isOverrideApplied()) {
            throw new IllegalStateException("Penalty override already applied to this submission.");
        }

        overrideDao.applyOverrideTransaction(submissionId, facultyId, reason, assignment.getWeight());

        // Re-archive updated submission
        submissionDao.findById(submissionId).ifPresent(updated -> {
            try { fileArchiver.archiveSubmission(updated); } catch (Exception ignored) {}
        });
    }

    public SubmissionDao getSubmissionDao() { return submissionDao; }
    public AssignmentDao getAssignmentDao() { return assignmentDao; }
    public FileArchiver getFileArchiver() { return fileArchiver; }

    public record EvaluationResult(SubmissionStatus status, double penaltyPercent, double finalMarks, double weight) {}
}
