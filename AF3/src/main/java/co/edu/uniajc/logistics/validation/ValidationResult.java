package co.edu.uniajc.logistics.validation;

import java.util.Optional;

public record ValidationResult(boolean accepted, String reason) {
    public static ValidationResult accept() { return new ValidationResult(true, ""); }
    public static ValidationResult reject(String reason) { return new ValidationResult(false, reason); }
    public Optional<String> rejectionReason() { return accepted ? Optional.empty() : Optional.of(reason); }
}
