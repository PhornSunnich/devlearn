package nichy.devlearn.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.CourseRequest;
import nichy.devlearn.service.CourseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseWebController {

    private final CourseService courseService;

    @GetMapping
    public String showCoursesPage(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("categories", courseService.getAllCategories());
        return "courses/list";
    }

    @PostMapping
    public String createFromForm(
            @RequestParam Long categoryId,
            @RequestParam String courseCode,
            @RequestParam String title,
            @RequestParam Integer credits,
            @RequestParam(required = false) String description
    ) {
        courseService.createCourse(new CourseRequest(categoryId, courseCode, title, credits, description));
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.getCourseById(id));
        model.addAttribute("categories", courseService.getAllCategories());
        return "courses/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(@PathVariable Long id, @Valid @ModelAttribute CourseRequest request) {
        courseService.updateCourse(id, request);
        return "redirect:/courses";
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/courses";
    }
}