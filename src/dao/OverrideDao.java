package dao;

import exceptions.DatabaseException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class OverrideDao {

    /**
     * Executes the penalty override as a single database transaction.
     * Inserts an audit record into penalty_overrides and updates submissions table.
     * UNIQUE(submission_id) constraint enforces the one-time rule at the database level.
     */
    public void applyOverrideTransaction(int submissionId, int facultyId, String reason, double fullWeight) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Manual transaction commit/rollback

            // 1. Insert audit record
            String insertSql = "INSERT INTO penalty_overrides (submission_id, faculty_id, reason, overridden_at) VALUES (?, ?, ?, ?);";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, submissionId);
                ps.setInt(2, facultyId);
                ps.setString(3, reason);
                ps.setString(4, LocalDateTime.now().toString());
                ps.executeUpdate();
            }

            // 2. Update submission marks & override flag
            String updateSql = "UPDATE submissions SET override_applied = 1, penalty_applied = 0.0, final_marks = ? WHERE id = ?;";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setDouble(1, fullWeight);
                ps.setInt(2, submissionId);
                ps.executeUpdate();
            }

            conn.commit(); // Success

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new DatabaseException("A penalty override has already been applied to this submission. Only one override is permitted.", e);
            }
            throw new DatabaseException("Failed to apply penalty override: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
}
