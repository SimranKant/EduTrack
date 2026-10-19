package model;

import java.time.LocalDateTime;

public class Assignment {

    private int id;
    private int facultyId;
    private int subjectId;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private double weight;
    private Category category;

    // Transient helper for UI display (e.g. "CS101: Java Programming")
    private String subjectName;

    public Assignment() {}

    public Assignment(int id, int facultyId, String title, String description,
                      LocalDateTime deadline, double weight, Category category) {
        this(id, facultyId, 0, title, description, deadline, weight, category, null);
    }

    public Assignment(int id, int facultyId, int subjectId, String title, String description,
                      LocalDateTime deadline, double weight, Category category) {
        this(id, facultyId, subjectId, title, description, deadline, weight, category, null);
    }

    public Assignment(int id, int facultyId, int subjectId, String title, String description,
                      LocalDateTime deadline, double weight, Category category, String subjectName) {
        this.id = id;
        this.facultyId = facultyId;
        this.subjectId = subjectId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.weight = weight;
        this.category = category;
        this.subjectName = subjectName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    @Override
    public String toString() {
        if (subjectName != null && !subjectName.isEmpty()) {
            return "[" + subjectName + "] " + title + " (" + weight + " pts)";
        }
        return title + " (" + weight + " pts)";
    }
}
