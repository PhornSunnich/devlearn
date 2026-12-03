package nichy.devlearn.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(
        @NotNull(message = "Category ID is required")
        Long categoryId,

        @NotBlank(message = "Course code is required")
        @Size(max = 30)
        String courseCode,

        @NotBlank(message = "Title is required")
        @Size(max = 150)
        String title,

        @NotNull(message = "Credits is required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits must not exceed 10")
        Integer credits,

        String description
) {}