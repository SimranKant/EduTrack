package dao;

import exceptions.DatabaseException;
import model.Assignment;
import model.Category;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AssignmentDao {

    private final DBConnection.RowMapper<Assignment> mapper = rs -> {
        int subId = 0;
        try {
            subId = rs.getInt("subject_id");
        } catch (Exception ignored) {}

        String subName = null;
        try {
            String code = rs.getString("subject_code");
            String name = rs.getString("subject_name");
            if (code != null && name != null) {
                subName = code + ": " + name;
            }
        } catch (Exception ignored) {}

        return new Assignment(
                rs.getInt("id"),
                rs.getInt("faculty_id"),
                subId,
                rs.getString("title"),
                rs.getString("description"),
                LocalDateTime.parse(rs.getString("deadline")),
                rs.getDouble("weight"),
                Category.valueOf(rs.getString("category")),
                subName
        );
    };

    public List<Assignment> findAll() {
        String sql = "SELECT a.*, s.code AS subject_code, s.name AS subject_name " +
                "FROM assignments a LEFT JOIN subjects s ON a.subject_id = s.id ORDER BY a.deadline;";
        return DBConnection.executeQuery(sql, mapper);
    }

    public List<Assignment> findByFacultyId(int facultyId) {
        String sql = "SELECT a.*, s.code AS subject_code, s.name AS subject_name " +
                "FROM assignments a LEFT JOIN subjects s ON a.subject_id = s.id " +
                "WHERE a.faculty_id = ? ORDER BY a.deadline;";
        return DBConnection.executeQuery(sql, mapper, facultyId);
    }

    public List<Assignment> findBySubjectId(int subjectId) {
        String sql = "SELECT a.*, s.code AS subject_code, s.name AS subject_name " +
                "FROM assignments a LEFT JOIN subjects s ON a.subject_id = s.id " +
                "WHERE a.subject_id = ? ORDER BY a.deadline;";
        return DBConnection.executeQuery(sql, mapper, subjectId);
    }

    public List<Assignment> findByStudentEnrollment(int studentId) {
        String sql = "SELECT a.*, s.code AS subject_code, s.name AS subject_name " +
                "FROM assignments a LEFT JOIN subjects s ON a.subject_id = s.id " +
                "WHERE a.subject_id IN (SELECT subject_id FROM student_subjects WHERE student_id = ?) " +
                "   OR (a.subject_id IS NULL AND a.faculty_id IN (SELECT faculty_id FROM student_faculty WHERE student_id = ?)) " +
                "ORDER BY a.deadline ASC;";
        return DBConnection.executeQuery(sql, mapper, studentId, studentId);
    }

    public Optional<Assignment> findById(int id) {
        String sql = "SELECT a.*, s.code AS subject_code, s.name AS subject_name " +
                "FROM assignments a LEFT JOIN subjects s ON a.subject_id = s.id WHERE a.id = ?;";
        List<Assignment> list = DBConnection.executeQuery(sql, mapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Assignment save(Assignment assignment) {
        if (assignment.getId() == 0) {
            String sql = "INSERT INTO assignments (faculty_id, subject_id, title, description, deadline, weight, category) VALUES (?, ?, ?, ?, ?, ?, ?);";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, assignment.getFacultyId());
                if (assignment.getSubjectId() > 0) {
                    ps.setInt(2, assignment.getSubjectId());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, assignment.getTitle());
                ps.setString(4, assignment.getDescription());
                ps.setString(5, assignment.getDeadline().toString());
                ps.setDouble(6, assignment.getWeight());
                ps.setString(7, assignment.getCategory().name());
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid();")) {
                    if (rs.next()) assignment.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Failed to insert assignment", e);
            }
        } else {
            String sql = "UPDATE assignments SET faculty_id = ?, subject_id = ?, title = ?, description = ?, deadline = ?, weight = ?, category = ? WHERE id = ?;";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, assignment.getFacultyId());
                if (assignment.getSubjectId() > 0) {
                    ps.setInt(2, assignment.getSubjectId());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, assignment.getTitle());
                ps.setString(4, assignment.getDescription());
                ps.setString(5, assignment.getDeadline().toString());
                ps.setDouble(6, assignment.getWeight());
                ps.setString(7, assignment.getCategory().name());
                ps.setInt(8, assignment.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update assignment", e);
            }
        }
        return assignment;
    }
}
