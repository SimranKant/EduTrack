package exceptions;

import model.SubmissionStatus;

/**
 * Checked exception thrown when a submission is LATE or REJECTED.
 * Carries penalty metrics for the UI controller to display to the student.
 */
public class LateSubmissionException extends Exception {

    private final double penaltyPercent;
    private final SubmissionStatus status;

    public LateSubmissionException(String message, double penaltyPercent, SubmissionStatus status) {
        super(message);
        this.penaltyPercent = penaltyPercent;
        this.status = status;
    }

    public double getPenaltyPercent() {
        return penaltyPercent;
    }

    public SubmissionStatus getStatus() {
        return status;
    }
}
