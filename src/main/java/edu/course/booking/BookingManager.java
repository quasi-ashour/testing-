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

        int totalAmountInCents = request.getTicketQuantity() * request.getPricePerTicketInCents();

        // Check availability only after validating the complete request and total.
        if (eventRepository.isSoldOut(request.getEventId())) {
            return BookingResult.soldOut();
        }

        final String transactionId;
        try {
            transactionId = paymentGateway.processPayment(totalAmountInCents);
        } catch (PaymentFailedException exception) {
            return BookingResult.paymentFailed();
        }

        // A gateway must return a valid transaction ID before a booking is saved.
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

    /** Checks the fields and ensures the total fits the existing int-based gateway. */
    private boolean isValidRequest(BookingRequest request) {
        if (request == null
                || request.getCustomerId() == null || request.getCustomerId().isBlank()
                || request.getEventId() == null || request.getEventId().isBlank()) {
            return false;
        }

        int quantity = request.getTicketQuantity();
        int price = request.getPricePerTicketInCents();

        return quantity >= 1 && quantity <= 5 && price > 0
                && price <= Integer.MAX_VALUE / quantity;
    }
}
