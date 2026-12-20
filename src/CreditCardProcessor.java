/**
 * Concrete implementor for direct card payments.
 */
public class CreditCardProcessor implements PaymentProcessor {
    @Override
    public String processPayment(double amount) {
        if (amount < 0.0) {
            throw new OCLConstraintViolationException("Payment amount cannot be negative.");
        }
        return "Processed card payment of £" + String.format("%.2f", amount) + " via CreditCardProcessor.";
    }
}
