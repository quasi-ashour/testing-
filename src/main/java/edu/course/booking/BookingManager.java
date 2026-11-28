package edu.course.booking;

import java.util.Objects;

/**
 * Coordinates the Milestone 1 booking workflow.
 * Dependencies are supplied through the constructor (dependency injection).
 */
public class BookingManager {
    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository) {
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "paymentGateway must not be null");
        this.notificationService = Objects.requireNonNull(notificationService, "notificationService must not be null");
        this.eventRepository = Objects.requireNonNull(eventRepository, "eventRepository must not be null");
    }

    /**
     * Attempts to book the requested tickets.
     *
     * @return SUCCESS with a transaction ID, or SOLD_OUT when no tickets remain
     * @throws IllegalArgumentException if the request is invalid or the total exceeds int range
     * @throws PaymentFailedException if payment fails or the gateway returns a blank transaction ID
     */
    public BookingResult book(BookingRequest request) throws PaymentFailedException {
        validateRequest(request);

        // Check availability only after the request has passed validation.
        if (eventRepository.isSoldOut(request.getEventId())) {
            return BookingResult.soldOut();
        }

        // Use exact arithmetic so an unusually large ticket price cannot silently overflow.
        final int totalAmountInCents;
        try {
            totalAmountInCents = Math.multiplyExact(
                    request.getTicketQuantity(),
                    request.getPricePerTicketInCents());
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("The total booking amount is too large.", exception);
        }

        String transactionId = paymentGateway.processPayment(totalAmountInCents);
        if (transactionId == null || transactionId.isBlank()) {
            throw new PaymentFailedException("Payment gateway did not return a valid transaction ID.");
        }

        // Save and notify only after successful payment.
        Booking booking = new Booking(
                request.getCustomerId(),
                request.getEventId(),
                request.getTicketQuantity(),
                request.getPricePerTicketInCents(),
                totalAmountInCents,
                transactionId);

        eventRepository.saveBooking(booking);
        notificationService.sendConfirmation(booking);

        return BookingResult.success(transactionId);
    }

    /** Rejects invalid requests before any dependency is called. */
    private void validateRequest(BookingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Booking request must not be null.");
        }
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be null, empty, or blank.");
        }
        if (request.getEventId() == null || request.getEventId().isBlank()) {
            throw new IllegalArgumentException("Event ID must not be null, empty, or blank.");
        }
        if (request.getTicketQuantity() < 1 || request.getTicketQuantity() > 5) {
            throw new IllegalArgumentException("Ticket quantity must be between 1 and 5.");
        }
        if (request.getPricePerTicketInCents() <= 0) {
            throw new IllegalArgumentException("Price per ticket must be greater than zero.");
        }
    }
}
