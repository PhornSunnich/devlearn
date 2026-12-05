package nichy.devlearn.dto;

import nichy.devlearn.entity.EnrollmentStatus;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentCode,
        String studentName,
        Long courseId,
        String courseCode,
        String courseTitle,
        EnrollmentStatus status,
        LocalDateTime enrolledAt
) {}
