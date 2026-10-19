package threads;

import dao.AssignmentDao;
import dao.SubmissionDao;
import model.Assignment;
import model.Submission;
import model.SubmissionStatus;
import service.LatePenaltyCalculator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Daemon thread that periodically checks submissions and updates status
 * as deadlines and cutoffs pass.
 * Uses Stream API for filtering and grouping.
 */
public class DeadlineMonitorThread extends Thread {

    private final SubmissionDao submissionDao;
    private final AssignmentDao assignmentDao;
    private volatile boolean running = true;

    public DeadlineMonitorThread(SubmissionDao submissionDao, AssignmentDao assignmentDao) {
        super("DeadlineMonitorThread");
        setDaemon(true);
        this.submissionDao = submissionDao;
        this.assignmentDao = assignmentDao;
    }

    @Override
    public void run() {
        System.out.println("[DeadlineMonitorThread] Started monitoring deadlines.");
        while (running) {
            try {
                checkDeadlines();
                Thread.sleep(15_000); // Check every 15 seconds
            } catch (InterruptedException e) {
                break;
            } catch (Exception e) {
                System.err.println("[DeadlineMonitorThread] Error in monitor cycle: " + e.getMessage());
            }
        }
        System.out.println("[DeadlineMonitorThread] Stopped.");
    }

    public void checkDeadlines() {
        List<Assignment> assignments = assignmentDao.findAll();
        List<Submission> submissions = submissionDao.findAll();

        if (assignments.isEmpty() || submissions.isEmpty()) return;

        // Stream evidence: Map assignments by ID
        Map<Integer, Assignment> assignmentMap = assignments.stream()
                .collect(Collectors.toMap(Assignment::getId, a -> a, (a1, a2) -> a1));

        // Stream evidence: filter submissions that need status recalculation
        submissions.stream()
                .filter(s -> !s.isOverrideApplied() && s.getStatus() != SubmissionStatus.REJECTED)
                .forEach(sub -> {
                    Assignment a = assignmentMap.get(sub.getAssignmentId());
                    if (a != null) {
                        SubmissionStatus newStatus = LatePenaltyCalculator.classifyStatus(a.getDeadline(), sub.getSubmittedAt());
                        if (newStatus != sub.getStatus()) {
                            sub.setStatus(newStatus);
                            if (newStatus == SubmissionStatus.REJECTED) {
                                sub.setPenaltyApplied(100.0);
                                sub.setFinalMarks(0.0);
                            } else if (newStatus == SubmissionStatus.LATE) {
                                long daysLate = LatePenaltyCalculator.computeDaysLate(a.getDeadline(), sub.getSubmittedAt());
                                double penalty = new LatePenaltyCalculator().calculatePenalty(daysLate, a.getWeight());
                                sub.setPenaltyApplied(penalty);
                                sub.setFinalMarks(LatePenaltyCalculator.computeFinalMarks(a.getWeight(), penalty));
                            }
                            submissionDao.save(sub);
                            System.out.printf("[DeadlineMonitorThread] Updated sub #%d to %s%n", sub.getId(), newStatus);
                        }
                    }
                });
    }

    public void stopMonitoring() {
        running = false;
        interrupt();
    }
}
