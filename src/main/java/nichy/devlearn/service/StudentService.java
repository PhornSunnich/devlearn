package nichy.devlearn.service;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.StudentRequest;
import nichy.devlearn.dto.StudentResponse;
import nichy.devlearn.entity.Student;
import nichy.devlearn.exception.ResourceNotFoundException;
import nichy.devlearn.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final ActivityLogService activityLogService;

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public StudentResponse getStudentById(Long id) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return toResponse(s);
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest req) {
        String code = req.studentCode().trim().toUpperCase();
        String email = req.email().trim().toLowerCase();

        if (studentRepository.existsByStudentCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Student code already exists: " + code);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        validateYearLevel(req.yearLevel());

        Student saved = studentRepository.save(Student.builder()
                .studentCode(code)
                .fullName(req.fullName().trim())
                .email(email)
                .program(req.program().trim())
                .yearLevel(req.yearLevel())
                .build());

        activityLogService.log(
                "CREATE",
                "STUDENT",
                String.valueOf(saved.getId()),
                "Registered student " + saved.getStudentCode() + " (" + saved.getFullName() + ")"
        );

        return toResponse(saved);
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest req) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String code = req.studentCode().trim().toUpperCase();
        String email = req.email().trim().toLowerCase();

        if (!s.getStudentCode().equalsIgnoreCase(code) && studentRepository.existsByStudentCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Student code already exists: " + code);
        }
        if (!s.getEmail().equalsIgnoreCase(email) && studentRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        validateYearLevel(req.yearLevel());

        s.setStudentCode(code);
        s.setFullName(req.fullName().trim());
        s.setEmail(email);
        s.setProgram(req.program().trim());
        s.setYearLevel(req.yearLevel());

        Student saved = studentRepository.save(s);

        activityLogService.log(
                "UPDATE",
                "STUDENT",
                String.valueOf(saved.getId()),
                "Updated student " + saved.getStudentCode() + " (" + saved.getFullName() + ")"
        );

        return toResponse(saved);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String summary = s.getStudentCode() + " (" + s.getFullName() + ")";
        studentRepository.delete(s);

        activityLogService.log(
                "DELETE",
                "STUDENT",
                String.valueOf(id),
                "Deleted student " + summary
        );
    }

    private void validateYearLevel(Integer yearLevel) {
        if (yearLevel == null || yearLevel < 1 || yearLevel > 6) {
            throw new IllegalArgumentException("Year level must be between 1 and 6.");
        }
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getId(), s.getStudentCode(), s.getFullName(),
                s.getEmail(), s.getProgram(), s.getYearLevel()
        );
    }
}