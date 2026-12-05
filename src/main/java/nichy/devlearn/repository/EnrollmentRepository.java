package nichy.devlearn.repository;

import nichy.devlearn.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByOrderByIdDesc();
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}