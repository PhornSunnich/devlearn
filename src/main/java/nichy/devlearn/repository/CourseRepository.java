package nichy.devlearn.repository;

import nichy.devlearn.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCourseCode(String courseCode);
    boolean existsByCategoryId(Long id);
    List<Course> findAllByOrderByIdDesc();
}
