package service;

import dao.AssignmentDao;
import model.Assignment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AssignmentService {

    private final AssignmentDao assignmentDao = new AssignmentDao();

    public List<Assignment> getAllAssignments() {
        return assignmentDao.findAll();
    }

    public List<Assignment> getAssignmentsForStudent(int studentId) {
        return assignmentDao.findByStudentEnrollment(studentId);
    }

    public List<Assignment> getAssignmentsByFaculty(int facultyId) {
        return assignmentDao.findByFacultyId(facultyId);
    }

    public List<Assignment> getAssignmentsBySubject(int subjectId) {
        return assignmentDao.findBySubjectId(subjectId);
    }

    public Optional<Assignment> getAssignmentById(int id) {
        return assignmentDao.findById(id);
    }

    public Assignment saveAssignment(Assignment assignment) {
        if (assignment.getTitle() == null || assignment.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Assignment title cannot be empty");
        }
        if (assignment.getWeight() <= 0) {
            throw new IllegalArgumentException("Assignment weight must be greater than 0");
        }
        if (assignment.getId() == 0 && assignment.getDeadline().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Deadline must be in the future");
        }
        return assignmentDao.save(assignment);
    }
}
