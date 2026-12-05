package nichy.devlearn.controller.api;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.EnrollmentRequest;
import nichy.devlearn.dto.EnrollmentResponse;
import nichy.devlearn.entity.EnrollmentStatus;
import nichy.devlearn.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentRestController {

    private final EnrollmentService enrollmentService;

    @GetMapping
    public List<EnrollmentResponse> getAll() {
        return enrollmentService.getAllEnrollments();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse create(@RequestBody EnrollmentRequest request) {
        return enrollmentService.createEnrollment(request);
    }

    @PatchMapping("/{id}/status")
    public EnrollmentResponse updateStatus(@PathVariable Long id, @RequestParam EnrollmentStatus status) {
        return enrollmentService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
    }
}