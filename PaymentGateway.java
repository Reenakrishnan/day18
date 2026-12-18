
package booking;

public interface PaymentGateway {

    boolean processPayment(double amount);
}