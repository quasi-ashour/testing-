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
     * @return SUCCESS with a transaction ID, INVALID_REQUEST, SOLD_OUT, or PAYMENT_FAILED
     */
    public BookingResult book(BookingRequest request) {
        if (!isValidRequest(request)) {
            return BookingResult.invalidRequest();
        }

        // Use exact arithmetic so an unusually large ticket price cannot silently overflow.
        final int totalAmountInCents;
        try {
            totalAmountInCents = Math.multiplyExact(
                    request.getTicketQuantity(),
                    request.getPricePerTicketInCents());
        } catch (ArithmeticException exception) {
            return BookingResult.invalidRequest();
        }

        // Check availability only after the request has passed validation.
        if (eventRepository.isSoldOut(request.getEventId())) {
            return BookingResult.soldOut();
        }

        final String transactionId;
        try {
            transactionId = paymentGateway.processPayment(totalAmountInCents);
        } catch (PaymentFailedException exception) {
            return BookingResult.paymentFailed();
        }

        if (transactionId == null || transactionId.isBlank()) {
            return BookingResult.paymentFailed();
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

    /** Checks whether a request is valid before any dependency is called. */
    private boolean isValidRequest(BookingRequest request) {
        if (request == null) {
            return false;
        }
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            return false;
        }
        if (request.getEventId() == null || request.getEventId().isBlank()) {
            return false;
        }
        if (request.getTicketQuantity() < 1 || request.getTicketQuantity() > 5) {
            return false;
        }
        return request.getPricePerTicketInCents() > 0;
    }
}
