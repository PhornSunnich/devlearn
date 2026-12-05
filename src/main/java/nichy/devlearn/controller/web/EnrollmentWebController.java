package nichy.devlearn.controller.web;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.EnrollmentRequest;
import nichy.devlearn.entity.EnrollmentStatus;
import nichy.devlearn.service.CourseService;
import nichy.devlearn.service.EnrollmentService;
import nichy.devlearn.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentWebController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;

    @GetMapping
    public String listEnrollments(Model model) {
        var students = studentService.getAllStudents();
        var enrollments = enrollmentService.getAllEnrollments();

        model.addAttribute("enrollments", enrollments);
        model.addAttribute("students", students);
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("statuses", EnrollmentStatus.values());
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("totalEnrollments", enrollments.size());
        return "enrollments/list";
    }

    @PostMapping
    public String enrollStudent(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam(defaultValue = "ENROLLED") EnrollmentStatus status,
            RedirectAttributes redirectAttributes
    ) {
        try {
            enrollmentService.createEnrollment(new EnrollmentRequest(studentId, courseId, status));
            redirectAttributes.addFlashAttribute("successMessage", "Student enrolled in course successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enrollments";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam EnrollmentStatus status,
            RedirectAttributes redirectAttributes
    ) {
        try {
            enrollmentService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Enrollment status updated to " + status + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enrollments";
    }

    @PostMapping("/{id}/delete")
    public String deleteEnrollment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.deleteEnrollment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Enrollment record removed.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enrollments";
    }
}