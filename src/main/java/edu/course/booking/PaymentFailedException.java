package edu.course.booking;

/** Signals that the payment gateway could not complete a payment. */
public class PaymentFailedException extends Exception {
    public PaymentFailedException(String message) {
        super(message);
    }

    public PaymentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
