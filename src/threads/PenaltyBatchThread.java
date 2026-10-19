package threads;

import dao.AssignmentDao;
import dao.SubmissionDao;
import model.Assignment;
import model.Submission;
import model.SubmissionStatus;
import service.LatePenaltyCalculator;
import util.FileArchiver;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Thread that recalculates penalties across late submissions in bulk
 * and updates serialized audit copies on disk.
 * Can be run on-demand via a button or in the background.
 */
public class PenaltyBatchThread extends Thread {

    private final SubmissionDao submissionDao;
    private final AssignmentDao assignmentDao;
    private final FileArchiver fileArchiver;
    private final LatePenaltyCalculator calculator = new LatePenaltyCalculator();

    public PenaltyBatchThread(SubmissionDao submissionDao, AssignmentDao assignmentDao, FileArchiver fileArchiver) {
        super("PenaltyBatchThread");
        this.submissionDao = submissionDao;
        this.assignmentDao = assignmentDao;
        this.fileArchiver = fileArchiver;
    }

    @Override
    public void run() {
        System.out.println("[PenaltyBatchThread] Running bulk penalty recalculation...");
        try {
            List<Submission> allSubs = submissionDao.findAll();
            List<Assignment> allAssignments = assignmentDao.findAll();

            // Stream evidence: Map assignments by ID
            Map<Integer, Assignment> assignmentMap = allAssignments.stream()
                    .collect(Collectors.toMap(Assignment::getId, a -> a, (a1, a2) -> a1));

            // Stream evidence: filter late submissions without override
            List<Submission> lateSubs = allSubs.stream()
                    .filter(s -> s.getStatus() == SubmissionStatus.LATE && !s.isOverrideApplied())
                    .collect(Collectors.toList());

            System.out.println("[PenaltyBatchThread] Found " + lateSubs.size() + " late submissions to recalculate.");

            for (Submission sub : lateSubs) {
                Assignment a = assignmentMap.get(sub.getAssignmentId());
                if (a == null) continue;

                long daysLate = LatePenaltyCalculator.computeDaysLate(a.getDeadline(), sub.getSubmittedAt());
                double penalty = calculator.calculatePenalty(daysLate, a.getWeight());
                double marks = LatePenaltyCalculator.computeFinalMarks(a.getWeight(), penalty);

                sub.setPenaltyApplied(penalty);
                sub.setFinalMarks(marks);
                submissionDao.save(sub);

                // File serialization audit copy
                fileArchiver.archiveSubmission(sub);
            }

            System.out.println("[PenaltyBatchThread] Batch recalculation completed successfully.");

        } catch (Exception e) {
            System.err.println("[PenaltyBatchThread] Batch error: " + e.getMessage());
        }
    }
}
