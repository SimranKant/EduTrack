package model;

/**
 * Represents an academic course subject taught by a faculty member.
 */
public class Subject {

    private int id;
    private String code;       // e.g. "CS101"
    private String name;       // e.g. "Java Programming"
    private int facultyId;     // FK to faculty
    private String facultyName;// Optional helper for UI display

    public Subject() {}

    public Subject(int id, String code, String name, int facultyId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.facultyId = facultyId;
    }

    public Subject(int id, String code, String name, int facultyId, String facultyName) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.facultyId = facultyId;
        this.facultyName = facultyName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    @Override
    public String toString() {
        if (facultyName != null && !facultyName.isEmpty()) {
            return code + ": " + name + " (Prof. " + facultyName + ")";
        }
        return code + ": " + name;
    }
}
