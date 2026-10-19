package service;

import model.SubmissionStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Implements late penalty calculation rules:
 * 1. Grace period: 3 hours penalty-free (ON_TIME)
 * 2. Day count: from original deadline, partial days rounded up
 * 3. Daily penalty: 3% of weight per day late
 * 4. Cap: 60% of weight
 * 5. Hard cutoff: > 7 days late -> REJECTED (0 marks)
 * 6. Minimum floor: 20% of weight for accepted late submissions
 */
public class LatePenaltyCalculator implements PenaltyCalculator {

    private static final long GRACE_HOURS = 3L;
    private static final double DAILY_RATE = 0.03; // 3%
    private static final double CAP = 0.60;        // 60%
    private static final long CUTOFF_DAYS = 7L;    // 7 days
    private static final double FLOOR = 0.20;      // 20% floor

    // Lambda: maps days late to penalty fraction (satisfies Lambda requirement)
    private final Function<Long, Double> daysToFraction = days -> Math.min(days * DAILY_RATE, CAP);

    @Override
    public double calculatePenalty(long daysLate, double weight) {
        return daysToFraction.apply(daysLate) * 100.0;
    }

    public static SubmissionStatus classifyStatus(LocalDateTime deadline, LocalDateTime submittedAt) {
        if (!submittedAt.isAfter(deadline)) {
            return SubmissionStatus.ON_TIME;
        }
        long secondsLate = Duration.between(deadline, submittedAt).toSeconds();
        if (secondsLate > CUTOFF_DAYS * 86400L) {
            return SubmissionStatus.REJECTED;
        }
        if (secondsLate <= GRACE_HOURS * 3600L) {
            return SubmissionStatus.ON_TIME;
        }
        return SubmissionStatus.LATE;
    }

    public static long computeDaysLate(LocalDateTime deadline, LocalDateTime submittedAt) {
        if (!submittedAt.isAfter(deadline)) {
            return 0L;
        }
        long secondsLate = Duration.between(deadline, submittedAt).toSeconds();
        long graceSeconds = GRACE_HOURS * 3600L;
        if (secondsLate <= graceSeconds) {
            return 0L;
        }
        return (long) Math.ceil(secondsLate / 86400.0);
    }

    public static double computeFinalMarks(double weight, double penaltyPercent) {
        double rawFinal = weight - ((penaltyPercent / 100.0) * weight);
        double minFloor = FLOOR * weight;
        return Math.max(rawFinal, minFloor);
    }
}
