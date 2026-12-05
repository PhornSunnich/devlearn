package nichy.devlearn.controller.web;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.service.CategoryService;
import nichy.devlearn.service.CourseService;
import nichy.devlearn.service.EnrollmentService;
import nichy.devlearn.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final CourseService courseService;
    private final CategoryService categoryService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        var courses = courseService.getAllCourses();
        var students = studentService.getAllStudents();
        var enrollments = enrollmentService.getAllEnrollments();

        model.addAttribute("totalCourses", courses.size());
        model.addAttribute("totalCategories", categoryService.getAllCategories().size());
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("totalEnrollments", enrollments.size());
        model.addAttribute("recentCourses", courses.stream().limit(5).toList());
        return "dashboard/index";
    }
}