package model;

public class Student extends Person {

    private String rollNumber;

    public Student() {}

    public Student(int id, String name, String email, String rollNumber) {
        super(id, name, email);
        this.rollNumber = rollNumber;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    @Override
    public String toString() {
        return name + " (" + rollNumber + ")";
    }
}
