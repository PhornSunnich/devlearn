package nichy.devlearn.dto;

import nichy.devlearn.entity.EnrollmentStatus;

public record EnrollmentRequest(
        Long studentId,
        Long courseId,
        EnrollmentStatus status
) {}