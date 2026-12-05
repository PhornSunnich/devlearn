package nichy.devlearn.dto;

public record StudentResponse(
        Long id,
        String studentCode,
        String fullName,
        String email,
        String program,
        Integer yearLevel
) {}