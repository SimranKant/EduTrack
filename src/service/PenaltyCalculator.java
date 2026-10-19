package service;

/**
 * Strategy interface for penalty calculation.
 */
public interface PenaltyCalculator {
    double calculatePenalty(long daysLate, double weight);
}
