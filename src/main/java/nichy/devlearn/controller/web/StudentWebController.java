package nichy.devlearn.controller.web;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.StudentRequest;
import nichy.devlearn.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentWebController {

    private final StudentService studentService;

    @GetMapping
    public String listStudents(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        return "students/list";
    }

    @PostMapping
    public String createStudent(
            @RequestParam String studentCode,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String program,
            @RequestParam Integer yearLevel,
            RedirectAttributes redirectAttributes
    ) {
        try {
            studentService.createStudent(new StudentRequest(studentCode, fullName, email, program, yearLevel));
            redirectAttributes.addFlashAttribute("successMessage", "Student \"" + fullName.trim() + "\" added successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("student", studentService.getStudentById(id));
            return "students/edit";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateStudent(
            @PathVariable Long id,
            @RequestParam String studentCode,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String program,
            @RequestParam Integer yearLevel,
            RedirectAttributes redirectAttributes
    ) {
        try {
            studentService.updateStudent(id, new StudentRequest(studentCode, fullName, email, program, yearLevel));
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
            return "redirect:/students";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/students";
    }
}