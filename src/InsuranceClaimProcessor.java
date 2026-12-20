/**
 * Concrete implementor for submitting insurance claims.
 */
public class InsuranceClaimProcessor implements PaymentProcessor {
    private final String policyNumber;

    public InsuranceClaimProcessor(String policyNumber) {
        if (policyNumber == null || policyNumber.isBlank()) {
            throw new OCLConstraintViolationException("Policy number must not be empty.");
        }
        this.policyNumber = policyNumber;
    }

    @Override
    public String processPayment(double amount) {
        if (amount < 0.0) {
            throw new OCLConstraintViolationException("Insurance claim amount cannot be negative.");
        }
        return "Submitted insurance claim of £" + String.format("%.2f", amount)
                + " for policy " + policyNumber + " via InsuranceClaimProcessor.";
    }
}
