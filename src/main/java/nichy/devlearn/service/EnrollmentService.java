package nichy.devlearn.service;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.EnrollmentRequest;
import nichy.devlearn.dto.EnrollmentResponse;
import nichy.devlearn.entity.Course;
import nichy.devlearn.entity.Enrollment;
import nichy.devlearn.entity.EnrollmentStatus;
import nichy.devlearn.entity.Student;
import nichy.devlearn.exception.ResourceNotFoundException;
import nichy.devlearn.repository.CourseRepository;
import nichy.devlearn.repository.EnrollmentRepository;
import nichy.devlearn.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ActivityLogService activityLogService;

    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EnrollmentResponse createEnrollment(EnrollmentRequest req) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(req.studentId(), req.courseId())) {
            throw new IllegalArgumentException("This student is already enrolled in the selected course.");
        }

        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + req.studentId()));

        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + req.courseId()));

        Enrollment saved = enrollmentRepository.save(Enrollment.builder()
                .student(student)
                .course(course)
                .status(req.status() != null ? req.status() : EnrollmentStatus.ENROLLED)
                .build());

        activityLogService.log(
                "CREATE",
                "ENROLLMENT",
                String.valueOf(saved.getId()),
                "Enrolled " + student.getStudentCode() + " in " + course.getCourseCode() + " (" + saved.getStatus() + ")"
        );

        return toResponse(saved);
    }

    @Transactional
    public EnrollmentResponse updateStatus(Long id, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));
        EnrollmentStatus previousStatus = enrollment.getStatus();
        enrollment.setStatus(status);

        Enrollment saved = enrollmentRepository.save(enrollment);

        activityLogService.log(
                "UPDATE",
                "ENROLLMENT",
                String.valueOf(saved.getId()),
                "Changed enrollment status for " + saved.getStudent().getStudentCode()
                        + " in " + saved.getCourse().getCourseCode()
                        + " from " + previousStatus + " to " + status
        );

        return toResponse(saved);
    }

    @Transactional
    public void deleteEnrollment(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));

        String summary = enrollment.getStudent().getStudentCode() + " from " + enrollment.getCourse().getCourseCode();
        enrollmentRepository.delete(enrollment);

        activityLogService.log(
                "DELETE",
                "ENROLLMENT",
                String.valueOf(id),
                "Removed enrollment of " + summary
        );
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return new EnrollmentResponse(
                e.getId(),
                e.getStudent().getId(),
                e.getStudent().getStudentCode(),
                e.getStudent().getFullName(),
                e.getCourse().getId(),
                e.getCourse().getCourseCode(),
                e.getCourse().getTitle(),
                e.getStatus(),
                e.getEnrolledAt()
        );
    }
}