/**
 * Thrown at runtime when an OCL invariant, precondition, or postcondition fails.
 */
public class OCLConstraintViolationException extends RuntimeException {
    public OCLConstraintViolationException(String message) {
        super("OCL Constraint Violation: " + message);
    }
}
