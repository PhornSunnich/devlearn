package nichy.devlearn.service;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.CourseRequest;
import nichy.devlearn.dto.CourseResponse;
import nichy.devlearn.entity.Category;
import nichy.devlearn.entity.Course;
import nichy.devlearn.exception.ResourceNotFoundException;
import nichy.devlearn.repository.CategoryRepository;
import nichy.devlearn.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return toResponse(course);
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        if (courseRepository.existsByCourseCode(request.courseCode())) {
            throw new IllegalArgumentException("Course code already exists: " + request.courseCode());
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        Course course = Course.builder()
                .category(category)
                .courseCode(request.courseCode().trim().toUpperCase())
                .title(request.title().trim())
                .credits(request.credits())
                .description(request.description())
                .build();

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCategory().getId(),
                course.getCategory().getName(),
                course.getCourseCode(),
                course.getTitle(),
                course.getCredits(),
                course.getDescription()
        );
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        course.setCategory(category);
        course.setCourseCode(request.courseCode().trim());
        course.setTitle(request.title().trim());
        course.setCredits(request.credits());
        course.setDescription(request.description());

        return toResponse(courseRepository.save(course));
    }
}