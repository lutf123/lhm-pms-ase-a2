/**
 * Optional insurance policy linked to a Patient (0..1).
 */
public class InsurancePolicy {
    private final String policyNumber;
    private final String providerName;
    private final double surchargeRate; // 0.0 to 1.0 (e.g., 0.10 = 10%)

    public InsurancePolicy(String policyNumber, String providerName, double surchargeRate) {
        if (policyNumber == null || policyNumber.isBlank()) {
            throw new OCLConstraintViolationException("Policy number must not be empty.");
        }
        if (surchargeRate < 0.0 || surchargeRate > 1.0) {
            throw new OCLConstraintViolationException("Surcharge rate must be between 0.0 and 1.0.");
        }
        this.policyNumber = policyNumber;
        this.providerName = providerName;
        this.surchargeRate = surchargeRate;
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getProviderName() { return providerName; }
    public double getSurchargeRate() { return surchargeRate; }

    public double calculateSurcharge(double baseCost) {
        if (baseCost < 0.0) {
            throw new OCLConstraintViolationException("Base cost cannot be negative.");
        }
        return Math.round(baseCost * surchargeRate * 100.0) / 100.0;
    }
}
