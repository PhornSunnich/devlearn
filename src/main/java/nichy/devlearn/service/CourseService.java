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
    private final ActivityLogService activityLogService;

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
        String code = request.courseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCode(code)) {
            throw new IllegalArgumentException("Course code already exists: " + code);
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        Course saved = courseRepository.save(Course.builder()
                .category(category)
                .courseCode(code)
                .title(request.title().trim())
                .credits(request.credits())
                .description(request.description())
                .build());

        activityLogService.log(
                "CREATE",
                "COURSE",
                String.valueOf(saved.getId()),
                "Created course " + saved.getCourseCode() + " - " + saved.getTitle()
        );

        return toResponse(saved);
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        course.setCategory(category);
        course.setCourseCode(request.courseCode().trim().toUpperCase());
        course.setTitle(request.title().trim());
        course.setCredits(request.credits());
        course.setDescription(request.description());

        Course saved = courseRepository.save(course);

        activityLogService.log(
                "UPDATE",
                "COURSE",
                String.valueOf(saved.getId()),
                "Updated course " + saved.getCourseCode() + " - " + saved.getTitle()
        );

        return toResponse(saved);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        String summary = course.getCourseCode() + " - " + course.getTitle();
        courseRepository.delete(course);

        activityLogService.log(
                "DELETE",
                "COURSE",
                String.valueOf(id),
                "Deleted course " + summary
        );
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
}