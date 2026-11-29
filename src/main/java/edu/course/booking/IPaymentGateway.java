package edu.course.booking;

/** Boundary for processing a payment. A successful call returns a transaction ID. */
public interface IPaymentGateway {
    String processPayment(int amountInCents) throws PaymentFailedException;
}
