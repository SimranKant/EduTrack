package dao;

import exceptions.DatabaseException;
import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class StudentDao {

    public List<Student> findAll() {
        String sql = "SELECT * FROM students ORDER BY name;";
        return DBConnection.executeQuery(sql, rs -> new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("roll_number")
        ));
    }

    public Optional<Student> findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?;";
        List<Student> list = DBConnection.executeQuery(sql, rs -> new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("roll_number")
        ), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Student save(Student student) {
        if (student.getId() == 0) {
            String sql = "INSERT INTO students (name, email, roll_number) VALUES (?, ?, ?);";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setString(3, student.getRollNumber());
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid();")) {
                    if (rs.next()) student.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Failed to save student", e);
            }
        } else {
            String sql = "UPDATE students SET name = ?, email = ?, roll_number = ? WHERE id = ?;";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setString(3, student.getRollNumber());
                ps.setInt(4, student.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update student", e);
            }
        }
        return student;
    }

    public void enroll(int studentId, int facultyId) {
        String sql = "INSERT OR IGNORE INTO student_faculty (student_id, faculty_id) VALUES (?, ?);";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, facultyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to enroll student", e);
        }
    }

    public void unenroll(int studentId, int facultyId) {
        String sql = "DELETE FROM student_faculty WHERE student_id = ? AND faculty_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, facultyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to unenroll student", e);
        }
    }

    public List<model.Faculty> getEnrolledFaculty(int studentId) {
        String sql = "SELECT f.* FROM faculty f " +
                "INNER JOIN student_faculty sf ON f.id = sf.faculty_id " +
                "WHERE sf.student_id = ? ORDER BY f.name;";
        return DBConnection.executeQuery(sql, rs -> new model.Faculty(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department")
        ), studentId);
    }

    public List<Student> getEnrolledStudents(int facultyId) {
        String sql = "SELECT s.* FROM students s " +
                "INNER JOIN student_faculty sf ON s.id = sf.student_id " +
                "WHERE sf.faculty_id = ? ORDER BY s.name;";
        return DBConnection.executeQuery(sql, rs -> new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("roll_number")
        ), facultyId);
    }
}
