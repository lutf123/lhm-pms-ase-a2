/**
 * Refined abstraction for insurance-backed payments.
 */
public class InsurancePayment extends Payment {
    public InsurancePayment(PaymentProcessor processor) {
        super(processor);
    }

    @Override
    public String makePayment(double amount) {
        return "[InsurancePayment] " + processor.processPayment(amount);
    }
}
