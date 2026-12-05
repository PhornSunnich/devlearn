package nichy.devlearn.repository;

import nichy.devlearn.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findAllByOrderByIdDesc();
    boolean existsByStudentCodeIgnoreCase(String studentCode);
    boolean existsByEmailIgnoreCase(String email);
}