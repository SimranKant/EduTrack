package dao;

import exceptions.DatabaseException;
import model.Submission;
import model.SubmissionStatus;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class SubmissionDao {

    private final DBConnection.RowMapper<Submission> mapper = rs -> new Submission(
            rs.getInt("id"),
            rs.getInt("student_id"),
            rs.getInt("assignment_id"),
            LocalDateTime.parse(rs.getString("submitted_at")),
            SubmissionStatus.valueOf(rs.getString("status")),
            rs.getString("file_path"),
            rs.getDouble("penalty_applied"),
            rs.getDouble("final_marks"),
            rs.getInt("override_applied") == 1
    );

    public List<Submission> findAll() {
        return DBConnection.executeQuery("SELECT * FROM submissions ORDER BY submitted_at DESC;", mapper);
    }

    public List<Submission> findByAssignmentId(int assignmentId) {
        return DBConnection.executeQuery("SELECT * FROM submissions WHERE assignment_id = ? ORDER BY submitted_at DESC;", mapper, assignmentId);
    }

    public List<Submission> findByStudentId(int studentId) {
        return DBConnection.executeQuery("SELECT * FROM submissions WHERE student_id = ? ORDER BY submitted_at DESC;", mapper, studentId);
    }

    public Optional<Submission> findById(int id) {
        List<Submission> list = DBConnection.executeQuery("SELECT * FROM submissions WHERE id = ?;", mapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Submission save(Submission submission) {
        if (submission.getId() == 0) {
            String sql = "INSERT INTO submissions (student_id, assignment_id, submitted_at, status, file_path, penalty_applied, final_marks, override_applied) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, submission.getStudentId());
                ps.setInt(2, submission.getAssignmentId());
                ps.setString(3, submission.getSubmittedAt().toString());
                ps.setString(4, submission.getStatus().name());
                ps.setString(5, submission.getFilePath());
                ps.setDouble(6, submission.getPenaltyApplied());
                ps.setDouble(7, submission.getFinalMarks());
                ps.setInt(8, submission.isOverrideApplied() ? 1 : 0);
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid();")) {
                    if (rs.next()) submission.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Failed to insert submission", e);
            }
        } else {
            String sql = "UPDATE submissions SET status = ?, penalty_applied = ?, final_marks = ?, override_applied = ?, file_path = ? WHERE id = ?;";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, submission.getStatus().name());
                ps.setDouble(2, submission.getPenaltyApplied());
                ps.setDouble(3, submission.getFinalMarks());
                ps.setInt(4, submission.isOverrideApplied() ? 1 : 0);
                ps.setString(5, submission.getFilePath());
                ps.setInt(6, submission.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update submission", e);
            }
        }
        return submission;
    }
}
