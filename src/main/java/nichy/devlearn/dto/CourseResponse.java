package nichy.devlearn.dto;

public record CourseResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String courseCode,
        String title,
        Integer credits,
        String description
) {}