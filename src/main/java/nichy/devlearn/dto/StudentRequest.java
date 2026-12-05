package nichy.devlearn.dto;

public record StudentRequest(
        String studentCode,
        String fullName,
        String email,
        String program,
        Integer yearLevel
) {}
