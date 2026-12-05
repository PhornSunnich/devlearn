package nichy.devlearn.controller.web;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.CourseRequest;
import nichy.devlearn.service.CategoryService;
import nichy.devlearn.service.CourseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseWebController {

    private final CourseService courseService;
    private final CategoryService categoryService;

    @GetMapping
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "courses/list";
    }

    @PostMapping
    public String createCourse(
            @RequestParam Long categoryId,
            @RequestParam String courseCode,
            @RequestParam String title,
            @RequestParam Integer credits,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes
    ) {
        try {
            courseService.createCourse(new CourseRequest(categoryId, courseCode, title, credits, description));
            redirectAttributes.addFlashAttribute("successMessage", "Course \"" + courseCode.trim() + "\" added successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("course", courseService.getCourseById(id));
            model.addAttribute("categories", categoryService.getAllCategories());
            return "courses/edit";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(
            @PathVariable Long id,
            @RequestParam Long categoryId,
            @RequestParam String courseCode,
            @RequestParam String title,
            @RequestParam Integer credits,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes
    ) {
        try {
            courseService.updateCourse(id, new CourseRequest(categoryId, courseCode, title, credits, description));
            redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully.");
            return "redirect:/courses";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/courses";
    }
}