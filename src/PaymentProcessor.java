/**
 * Bridge pattern implementor interface for backend payment handling.
 */
public interface PaymentProcessor {
    String processPayment(double amount);
}
