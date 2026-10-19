package dao;

import exceptions.DatabaseException;
import model.Faculty;
import util.DBConnection;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class FacultyDao {

    public List<Faculty> findAll() {
        String sql = "SELECT * FROM faculty ORDER BY name;";
        return DBConnection.executeQuery(sql, rs -> new Faculty(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department")
        ));
    }

    public Optional<Faculty> findById(int id) {
        String sql = "SELECT * FROM faculty WHERE id = ?;";
        List<Faculty> list = DBConnection.executeQuery(sql, rs -> new Faculty(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department")
        ), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Faculty save(Faculty faculty) {
        if (faculty.getId() == 0) {
            String sql = "INSERT INTO faculty (name, email, department) VALUES (?, ?, ?);";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, faculty.getName());
                ps.setString(2, faculty.getEmail());
                ps.setString(3, faculty.getDepartment());
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid();")) {
                    if (rs.next()) faculty.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Failed to save faculty", e);
            }
        } else {
            String sql = "UPDATE faculty SET name = ?, email = ?, department = ? WHERE id = ?;";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, faculty.getName());
                ps.setString(2, faculty.getEmail());
                ps.setString(3, faculty.getDepartment());
                ps.setInt(4, faculty.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update faculty", e);
            }
        }
        return faculty;
    }
}
