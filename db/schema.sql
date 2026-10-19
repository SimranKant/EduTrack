-- Digital Assignment Submission Tracker - SQLite Schema

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role          TEXT NOT NULL CHECK(role IN ('STUDENT', 'FACULTY', 'ADMIN')),
    person_id     INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,
    email       TEXT NOT NULL UNIQUE,
    roll_number TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS faculty (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT NOT NULL,
    email      TEXT NOT NULL UNIQUE,
    department TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS assignments (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    faculty_id INTEGER NOT NULL,
    subject_id INTEGER,                          -- FK to subjects; NULL for legacy rows
    title      TEXT NOT NULL,
    description TEXT,
    deadline   TEXT NOT NULL,
    weight     REAL NOT NULL CHECK(weight > 0),
    category   TEXT NOT NULL CHECK(category IN ('QUIZ', 'MAJOR')),
    FOREIGN KEY (faculty_id) REFERENCES faculty(id)   ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id)  ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS submissions (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id       INTEGER NOT NULL,
    assignment_id    INTEGER NOT NULL,
    submitted_at     TEXT NOT NULL,
    status           TEXT NOT NULL CHECK(status IN ('ON_TIME', 'LATE', 'REJECTED')),
    file_path        TEXT,
    penalty_applied  REAL NOT NULL DEFAULT 0.0,
    final_marks      REAL NOT NULL DEFAULT 0.0,
    override_applied INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (student_id)    REFERENCES students(id)    ON DELETE CASCADE,
    FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE
);

-- UNIQUE(submission_id) enforces one-time override at database level
CREATE TABLE IF NOT EXISTS penalty_overrides (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    submission_id INTEGER NOT NULL UNIQUE,
    faculty_id    INTEGER NOT NULL,
    reason        TEXT NOT NULL,
    overridden_at TEXT NOT NULL,
    FOREIGN KEY (submission_id) REFERENCES submissions(id) ON DELETE CASCADE,
    FOREIGN KEY (faculty_id)    REFERENCES faculty(id)    ON DELETE CASCADE
);

-- Mapping table for student-faculty course enrollments
CREATE TABLE IF NOT EXISTS student_faculty (
    student_id INTEGER NOT NULL,
    faculty_id INTEGER NOT NULL,
    PRIMARY KEY (student_id, faculty_id),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE
);

-- Subjects (courses taught by a faculty member)
CREATE TABLE IF NOT EXISTS subjects (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    code       TEXT NOT NULL UNIQUE,   -- e.g. "CS101"
    name       TEXT NOT NULL,          -- e.g. "Java Programming"
    faculty_id INTEGER NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE
);

-- Student-subject enrollment mapping (many-to-many)
CREATE TABLE IF NOT EXISTS student_subjects (
    student_id INTEGER NOT NULL,
    subject_id INTEGER NOT NULL,
    PRIMARY KEY (student_id, subject_id),
    FOREIGN KEY (student_id) REFERENCES students(id)  ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id)  ON DELETE CASCADE
);
