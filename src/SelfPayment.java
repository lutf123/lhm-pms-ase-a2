/**
 * Refined abstraction for direct out-of-pocket patient payments.
 */
public class SelfPayment extends Payment {
    public SelfPayment(PaymentProcessor processor) {
        super(processor);
    }

    @Override
    public String makePayment(double amount) {
        return "[SelfPayment] " + processor.processPayment(amount);
    }
}
