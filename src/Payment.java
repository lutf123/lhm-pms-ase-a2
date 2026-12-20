/**
 * Bridge pattern abstraction holding a PaymentProcessor reference.
 */
public abstract class Payment {
    protected final PaymentProcessor processor;

    public Payment(PaymentProcessor processor) {
        if (processor == null) {
            throw new OCLConstraintViolationException("Payment must have a valid PaymentProcessor.");
        }
        this.processor = processor;
    }

    public abstract String makePayment(double amount);
}
