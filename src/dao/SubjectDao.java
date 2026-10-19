package dao;

import exceptions.DatabaseException;
import model.Student;
import model.Subject;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public class SubjectDao {

    private final DBConnection.RowMapper<Subject> mapper = rs -> new Subject(
            rs.getInt("id"),
            rs.getString("code"),
            rs.getString("name"),
            rs.getInt("faculty_id"),
            rs.getString("faculty_name")
    );

    public List<Subject> findAll() {
        String sql = "SELECT s.id, s.code, s.name, s.faculty_id, f.name AS faculty_name " +
                "FROM subjects s JOIN faculty f ON s.faculty_id = f.id ORDER BY s.code ASC;";
        return DBConnection.executeQuery(sql, mapper);
    }

    public Optional<Subject> findById(int id) {
        String sql = "SELECT s.id, s.code, s.name, s.faculty_id, f.name AS faculty_name " +
                "FROM subjects s JOIN faculty f ON s.faculty_id = f.id WHERE s.id = ?;";
        List<Subject> list = DBConnection.executeQuery(sql, mapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Subject> findByFacultyId(int facultyId) {
        String sql = "SELECT s.id, s.code, s.name, s.faculty_id, f.name AS faculty_name " +
                "FROM subjects s JOIN faculty f ON s.faculty_id = f.id WHERE s.faculty_id = ? ORDER BY s.code ASC;";
        return DBConnection.executeQuery(sql, mapper, facultyId);
    }

    public List<Subject> findEnrolledByStudentId(int studentId) {
        String sql = "SELECT s.id, s.code, s.name, s.faculty_id, f.name AS faculty_name " +
                "FROM subjects s JOIN faculty f ON s.faculty_id = f.id " +
                "JOIN student_subjects ss ON s.id = ss.subject_id " +
                "WHERE ss.student_id = ? ORDER BY s.code ASC;";
        return DBConnection.executeQuery(sql, mapper, studentId);
    }

    public Subject save(Subject subject) {
        if (subject.getId() == 0) {
            String sql = "INSERT INTO subjects (code, name, faculty_id) VALUES (?, ?, ?);";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, subject.getCode().trim().toUpperCase());
                ps.setString(2, subject.getName().trim());
                ps.setInt(3, subject.getFacultyId());
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid();")) {
                    if (rs.next()) subject.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Failed to save subject: " + e.getMessage(), e);
            }
        } else {
            String sql = "UPDATE subjects SET code = ?, name = ?, faculty_id = ? WHERE id = ?;";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, subject.getCode().trim().toUpperCase());
                ps.setString(2, subject.getName().trim());
                ps.setInt(3, subject.getFacultyId());
                ps.setInt(4, subject.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update subject: " + e.getMessage(), e);
            }
        }
        return subject;
    }

    public void enrollStudent(int studentId, int subjectId) {
        String sql = "INSERT OR IGNORE INTO student_subjects (student_id, subject_id) VALUES (?, ?);";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();

            // Also keep student_faculty in sync
            Optional<Subject> sub = findById(subjectId);
            if (sub.isPresent()) {
                String sfSql = "INSERT OR IGNORE INTO student_faculty (student_id, faculty_id) VALUES (?, ?);";
                try (PreparedStatement sfPs = conn.prepareStatement(sfSql)) {
                    sfPs.setInt(1, studentId);
                    sfPs.setInt(2, sub.get().getFacultyId());
                    sfPs.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to enroll student in subject", e);
        }
    }

    public void unenrollStudent(int studentId, int subjectId) {
        String sql = "DELETE FROM student_subjects WHERE student_id = ? AND subject_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to unenroll student from subject", e);
        }
    }

    public List<Student> getEnrolledStudents(int subjectId) {
        String sql = "SELECT st.id, st.name, st.email, st.roll_number " +
                "FROM students st JOIN student_subjects ss ON st.id = ss.student_id " +
                "WHERE ss.subject_id = ? ORDER BY st.name ASC;";
        return DBConnection.executeQuery(sql, rs -> new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("roll_number")
        ), subjectId);
    }
}
