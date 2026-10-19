package util;

import exceptions.DatabaseException;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages SQLite database connection and provides a generic query helper.
 */
public class DBConnection {

    private static final String DB_PATH = "db/tracker.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            new File("db").mkdirs();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC Driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA journal_mode = WAL;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    /**
     * Functional interface for generic row mapping (satisfies Generics & Lambda requirement).
     */
    @FunctionalInterface
    public interface RowMapper<T> {
        T mapRow(ResultSet rs) throws SQLException;
    }

    /**
     * Generic query execution helper method.
     * Executes a parameterized query and maps rows into a List<T>.
     */
    public static <T> List<T> executeQuery(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database query failed: " + sql, e);
        }
        return results;
    }

    /**
     * SHA-256 password hashing via java.security.MessageDigest.
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Initializes database tables and seed accounts.
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL UNIQUE, " +
                    "password_hash TEXT NOT NULL, " +
                    "role TEXT NOT NULL CHECK(role IN ('STUDENT', 'FACULTY', 'ADMIN')), " +
                    "person_id INTEGER NOT NULL);");

            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "roll_number TEXT NOT NULL UNIQUE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS faculty (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "department TEXT NOT NULL);");

            stmt.execute("CREATE TABLE IF NOT EXISTS assignments (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "faculty_id INTEGER NOT NULL, " +
                    "title TEXT NOT NULL, " +
                    "description TEXT, " +
                    "deadline TEXT NOT NULL, " +
                    "weight REAL NOT NULL CHECK(weight > 0), " +
                    "category TEXT NOT NULL CHECK(category IN ('QUIZ', 'MAJOR')), " +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS submissions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "student_id INTEGER NOT NULL, " +
                    "assignment_id INTEGER NOT NULL, " +
                    "submitted_at TEXT NOT NULL, " +
                    "status TEXT NOT NULL CHECK(status IN ('ON_TIME', 'LATE', 'REJECTED')), " +
                    "file_path TEXT, " +
                    "penalty_applied REAL NOT NULL DEFAULT 0.0, " +
                    "final_marks REAL NOT NULL DEFAULT 0.0, " +
                    "override_applied INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS penalty_overrides (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "submission_id INTEGER NOT NULL UNIQUE, " +
                    "faculty_id INTEGER NOT NULL, " +
                    "reason TEXT NOT NULL, " +
                    "overridden_at TEXT NOT NULL, " +
                    "FOREIGN KEY (submission_id) REFERENCES submissions(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS student_faculty (" +
                    "student_id INTEGER NOT NULL, " +
                    "faculty_id INTEGER NOT NULL, " +
                    "PRIMARY KEY (student_id, faculty_id), " +
                    "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE);");

            // 8. Subjects (Courses taught by Faculty)
            stmt.execute("CREATE TABLE IF NOT EXISTS subjects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "code TEXT NOT NULL UNIQUE, " +
                    "name TEXT NOT NULL, " +
                    "faculty_id INTEGER NOT NULL, " +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE);");

            // 9. Student-Subject Enrollments
            stmt.execute("CREATE TABLE IF NOT EXISTS student_subjects (" +
                    "student_id INTEGER NOT NULL, " +
                    "subject_id INTEGER NOT NULL, " +
                    "PRIMARY KEY (student_id, subject_id), " +
                    "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE);");

            // Migration: Add subject_id column to assignments if not present
            try {
                stmt.execute("ALTER TABLE assignments ADD COLUMN subject_id INTEGER REFERENCES subjects(id);");
            } catch (SQLException ignored) {
                // Column already exists
            }

            // Seed sample data if empty
            boolean usersEmpty = false;
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users;")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    usersEmpty = true;
                }
            }

            if (usersEmpty) {
                insertSeedData(conn);
            } else {
                ensureAdminExists(conn);
            }
            ensureSeedEnrollments(conn);
            ensureSeedSubjectsAndEnrollments(conn);

        } catch (SQLException e) {
            throw new DatabaseException("Database initialization failed", e);
        }
    }

    private static void ensureAdminExists(Connection conn) {
        boolean adminExists = false;
        try (PreparedStatement checkAdmin = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = 'admin';");
             ResultSet rs = checkAdmin.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                adminExists = true;
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Error checking admin user: " + ex.getMessage());
        }

        if (!adminExists) {
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password_hash, role, person_id) VALUES (?, ?, ?, ?);")) {
                ps.setString(1, "admin");
                ps.setString(2, hashPassword("pass123"));
                ps.setString(3, "ADMIN");
                ps.setInt(4, 0);
                ps.executeUpdate();
                System.out.println("[DBConnection] Seed admin user created (username: admin, password: pass123)");
            } catch (SQLException e) {
                migrateUsersTableForAdmin(conn);
            }
        }
    }

    private static void migrateUsersTableForAdmin(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("DROP TABLE IF EXISTS users_temp;");
            stmt.execute("CREATE TABLE users_temp (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL UNIQUE, " +
                    "password_hash TEXT NOT NULL, " +
                    "role TEXT NOT NULL CHECK(role IN ('STUDENT', 'FACULTY', 'ADMIN')), " +
                    "person_id INTEGER NOT NULL);");
            stmt.execute("INSERT INTO users_temp (id, username, password_hash, role, person_id) SELECT id, username, password_hash, role, person_id FROM users;");
            stmt.execute("DROP TABLE users;");
            stmt.execute("ALTER TABLE users_temp RENAME TO users;");
            stmt.execute("PRAGMA foreign_keys = ON;");

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password_hash, role, person_id) VALUES (?, ?, ?, ?);")) {
                ps.setString(1, "admin");
                ps.setString(2, hashPassword("pass123"));
                ps.setString(3, "ADMIN");
                ps.setInt(4, 0);
                ps.executeUpdate();
                System.out.println("[DBConnection] Migrated users table and created admin user (username: admin, password: pass123).");
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Failed to migrate users table: " + ex.getMessage());
        }
    }

    private static void insertSeedData(Connection conn) throws SQLException {
        String passHash = hashPassword("pass123");

        // 1. Faculty
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO faculty (name, email, department) VALUES (?, ?, ?);")) {
            ps.setString(1, "Alice Johnson"); ps.setString(2, "alice@uni.edu"); ps.setString(3, "Computer Science");
            ps.executeUpdate();
            ps.setString(1, "Bob Williams");  ps.setString(2, "bob@uni.edu");   ps.setString(3, "Mathematics");
            ps.executeUpdate();
        }

        // 2. Students
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO students (name, email, roll_number) VALUES (?, ?, ?);")) {
            ps.setString(1, "Carol Davis"); ps.setString(2, "carol@uni.edu"); ps.setString(3, "CS2026-001");
            ps.executeUpdate();
            ps.setString(1, "Dave Evans");  ps.setString(2, "dave@uni.edu");  ps.setString(3, "CS2026-002");
            ps.executeUpdate();
        }

        // 3. Users (Auth)
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password_hash, role, person_id) VALUES (?, ?, ?, ?);")) {
            ps.setString(1, "admin"); ps.setString(2, passHash); ps.setString(3, "ADMIN");   ps.setInt(4, 0);
            ps.executeUpdate();
            ps.setString(1, "alice"); ps.setString(2, passHash); ps.setString(3, "FACULTY"); ps.setInt(4, 1);
            ps.executeUpdate();
            ps.setString(1, "bob");   ps.setString(2, passHash); ps.setString(3, "FACULTY"); ps.setInt(4, 2);
            ps.executeUpdate();
            ps.setString(1, "carol"); ps.setString(2, passHash); ps.setString(3, "STUDENT"); ps.setInt(4, 1);
            ps.executeUpdate();
            ps.setString(1, "dave");  ps.setString(2, passHash); ps.setString(3, "STUDENT"); ps.setInt(4, 2);
            ps.executeUpdate();
        }

        // 4. Sample Assignments
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO assignments (faculty_id, title, description, deadline, weight, category) VALUES (?, ?, ?, ?, ?, ?);")) {
            ps.setInt(1, 1);
            ps.setString(2, "Quiz 1: OOP Principles");
            ps.setString(3, "Submit a single PDF or Java code archive covering OOP concepts.");
            ps.setString(4, LocalDateTime.now().plusDays(5).toString());
            ps.setDouble(5, 30.0);
            ps.setString(6, "QUIZ");
            ps.executeUpdate();

            ps.setInt(1, 1);
            ps.setString(2, "Major Project: Tracker Design");
            ps.setString(3, "Full implementation and documentation submission.");
            ps.setString(4, LocalDateTime.now().plusDays(10).toString());
            ps.setDouble(5, 50.0);
            ps.setString(6, "MAJOR");
            ps.executeUpdate();
        }

        // 5. Sample Enrollments
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO student_faculty (student_id, faculty_id) VALUES (?, ?);")) {
            // Carol (id 1) enrolled with Alice (id 1) and Bob (id 2)
            ps.setInt(1, 1); ps.setInt(2, 1); ps.executeUpdate();
            ps.setInt(1, 1); ps.setInt(2, 2); ps.executeUpdate();
            // Dave (id 2) enrolled with Alice (id 1)
            ps.setInt(1, 2); ps.setInt(2, 1); ps.executeUpdate();
        }

        System.out.println("[DBConnection] Seed data inserted successfully. Default password for all users: pass123");
    }

    private static void ensureSeedEnrollments(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM student_faculty;")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO student_faculty (student_id, faculty_id) VALUES (?, ?);")) {
                    ps.setInt(1, 1); ps.setInt(2, 1); ps.executeUpdate();
                    ps.setInt(1, 1); ps.setInt(2, 2); ps.executeUpdate();
                    ps.setInt(1, 2); ps.setInt(2, 1); ps.executeUpdate();
                }
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Error checking student_faculty: " + ex.getMessage());
        }
    }

    private static void ensureSeedSubjectsAndEnrollments(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM subjects;")) {
            if (rs.next() && rs.getInt(1) == 0) {
                // 1. Insert seed subjects
                // Alice Johnson (Faculty id 1): CS101 and CS102
                // Bob Williams (Faculty id 2): MA101 and MA102
                try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO subjects (id, code, name, faculty_id) VALUES (?, ?, ?, ?);")) {
                    ps.setInt(1, 1); ps.setString(2, "CS101"); ps.setString(3, "Java Programming"); ps.setInt(4, 1); ps.executeUpdate();
                    ps.setInt(1, 2); ps.setString(2, "CS102"); ps.setString(3, "Data Structures & Algorithms"); ps.setInt(4, 1); ps.executeUpdate();
                    ps.setInt(1, 3); ps.setString(2, "MA101"); ps.setString(3, "Discrete Mathematics"); ps.setInt(4, 2); ps.executeUpdate();
                    ps.setInt(1, 4); ps.setString(2, "MA102"); ps.setString(3, "Probability & Statistics"); ps.setInt(4, 2); ps.executeUpdate();
                    System.out.println("[DBConnection] Seed subjects initialized.");
                }
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Error initializing subjects: " + ex.getMessage());
        }

        // 2. Ensure existing assignments have subject_id mapped
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE assignments SET subject_id = 1 WHERE (subject_id IS NULL OR subject_id = 0) AND faculty_id = 1;");
            stmt.executeUpdate("UPDATE assignments SET subject_id = 3 WHERE (subject_id IS NULL OR subject_id = 0) AND faculty_id = 2;");

            // Add assignments for CS102 and MA101 if not present
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM assignments WHERE title LIKE '%Data Structures%' OR title LIKE '%Graph%' OR title LIKE '%Binary%';")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO assignments (faculty_id, subject_id, title, description, deadline, weight, category) VALUES (?, ?, ?, ?, ?, ?, ?);")) {
                        // CS102 Assignment
                        ps.setInt(1, 1);
                        ps.setInt(2, 2);
                        ps.setString(3, "Lab 2: Binary Search Trees");
                        ps.setString(4, "Implement balanced BST and traversal methods in Java.");
                        ps.setString(5, LocalDateTime.now().plusDays(7).toString());
                        ps.setDouble(6, 40.0);
                        ps.setString(7, "MAJOR");
                        ps.executeUpdate();

                        // MA101 Assignment
                        ps.setInt(1, 2);
                        ps.setInt(2, 3);
                        ps.setString(3, "Problem Set 1: Graph Theory & Logic");
                        ps.setString(4, "Solve questions on Eulerian paths and predicate calculus.");
                        ps.setString(5, LocalDateTime.now().plusDays(4).toString());
                        ps.setDouble(6, 25.0);
                        ps.setString(7, "QUIZ");
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Error mapping assignments to subjects: " + ex.getMessage());
        }

        // 3. Seed student_subjects enrollments
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM student_subjects;")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO student_subjects (student_id, subject_id) VALUES (?, ?);")) {
                    // Carol (id 1): enrolled in CS101 (id 1) and MA101 (id 3)
                    ps.setInt(1, 1); ps.setInt(2, 1); ps.executeUpdate();
                    ps.setInt(1, 1); ps.setInt(2, 3); ps.executeUpdate();

                    // Dave (id 2): enrolled in CS101 (id 1) and CS102 (id 2)
                    ps.setInt(1, 2); ps.setInt(2, 1); ps.executeUpdate();
                    ps.setInt(1, 2); ps.setInt(2, 2); ps.executeUpdate();
                    System.out.println("[DBConnection] Seed student_subjects initialized.");
                }
            }
        } catch (SQLException ex) {
            System.err.println("[DBConnection] Error checking student_subjects: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        initializeDatabase();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            System.out.println("Registered Users in Database:");
            try (ResultSet rs = stmt.executeQuery("SELECT id, username, role FROM users;")) {
                while (rs.next()) {
                    System.out.printf(" - ID: %d | Username: %s | Role: %s%n",
                            rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                }
            }

            System.out.println("Active Student-Faculty Enrollments:");
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT s.name AS sname, f.name AS fname, f.department FROM student_faculty sf " +
                    "JOIN students s ON sf.student_id = s.id " +
                    "JOIN faculty f ON sf.faculty_id = f.id;")) {
                while (rs.next()) {
                    System.out.printf(" - Student %s -> Faculty %s (%s)%n",
                            rs.getString("sname"), rs.getString("fname"), rs.getString("department"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
