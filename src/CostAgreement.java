import java.time.LocalDateTime;

/**
 * Records a quoted treatment cost and whether the patient accepted it.
 */
public class CostAgreement {
    private final double baseEstimate;
    private final double surcharge;
    private final double totalQuotedCost;
    private final boolean accepted;
    private final LocalDateTime decisionTimestamp;

    public CostAgreement(double baseEstimate, double surcharge, boolean accepted) {
        if (baseEstimate < 0.0 || surcharge < 0.0) {
            throw new OCLConstraintViolationException("Quoted costs cannot be negative.");
        }
        this.baseEstimate = baseEstimate;
        this.surcharge = surcharge;
        this.totalQuotedCost = Math.round((baseEstimate + surcharge) * 100.0) / 100.0;
        this.accepted = accepted;
        this.decisionTimestamp = LocalDateTime.now();
    }

    public double getBaseEstimate() { return baseEstimate; }
    public double getSurcharge() { return surcharge; }
    public double getTotalQuotedCost() { return totalQuotedCost; }
    public boolean isAccepted() { return accepted; }
    public LocalDateTime getDecisionTimestamp() { return decisionTimestamp; }
}
