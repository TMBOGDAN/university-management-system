package main;

public class ValidationUtils {
    
    private ValidationUtils() {
    }

    public static void validateGradeValue(int gradeValue) {
        if (gradeValue < 1 || gradeValue > 10) {
            throw new IllegalArgumentException("Grade value must be between 1 and 10. Received: " + gradeValue);
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }

    public static void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0");
        }
    }

    public static void validateCredits(int credits) {
        validatePositive(credits, "Credits");
        if (credits > 6) {
            throw new IllegalArgumentException("Credits cannot exceed 6");
        }
    }

    public static void validateSemester(int semester) {
        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Semester must be 1 or 2");
        }
    }
}
