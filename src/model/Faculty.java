package model;

public class Faculty extends Person {

    private String department;

    public Faculty() {}

    public Faculty(int id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "FACULTY";
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return department + " - Prof. " + name;
    }
}
