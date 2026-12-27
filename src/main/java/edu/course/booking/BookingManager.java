
package edu.course.booking;

import com.ticketbooking.DiscountCalculator;

import java.util.Objects;

/**
 * Coordinates the booking workflow.
 * Calculates the customer's discount before processing payment.
 */
public class BookingManager {

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;
    private final DiscountCalculator discountCalculator;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository) {

        this.paymentGateway = Objects.requireNonNull(
                paymentGateway, "paymentGateway must not be null");

        this.notificationService = Objects.requireNonNull(
                notificationService, "notificationService must not be null");

        this.eventRepository = Objects.requireNonNull(
                eventRepository, "eventRepository must not be null");

        this.discountCalculator = new DiscountCalculator();
    }

    /**
     * Attempts to book the requested tickets.
     *
     * Calculates the discount before checking availability
     * or contacting external dependencies.
     */
    public BookingResult book(BookingRequest request) {

        if (!isValidRequest(request)) {
            return BookingResult.invalidRequest();
        }

        int subtotalInCents =
                request.getTicketQuantity()
                * request.getPricePerTicketInCents();

        final int discountPercentage;

        try {
            discountPercentage = discountCalculator.calculateDiscount(
                    request.getCustomerType(),
                    request.getTotalOrdersInLastYear(),
                    request.isSubscribedToNewsletter());

        } catch (IllegalArgumentException exception) {
            return BookingResult.invalidRequest();
        }

        // Use long arithmetic to prevent overflow during percentage calculation.
        int discountInCents = (int) (
                (long) subtotalInCents * discountPercentage / 100
        );

        int finalAmountInCents = subtotalInCents - discountInCents;

        // Check availability only after all request validation.
        if (eventRepository.isSoldOut(request.getEventId())) {
            return BookingResult.soldOut();
        }

        final String transactionId;

        try {
            transactionId = paymentGateway.processPayment(finalAmountInCents);

        } catch (PaymentFailedException exception) {
            return BookingResult.paymentFailed();
        }

        // A successful payment must return a valid transaction ID.
        if (transactionId == null || transactionId.isBlank()) {
            return BookingResult.paymentFailed();
        }

        // Save the booking using the actual amount charged.
        Booking booking = new Booking(
                request.getCustomerId(),
                request.getEventId(),
                request.getTicketQuantity(),
                request.getPricePerTicketInCents(),
                finalAmountInCents,
                transactionId);

        eventRepository.saveBooking(booking);

        notificationService.sendConfirmation(booking);

        return BookingResult.success(transactionId);
    }

    /**
     * Validates the original booking information.
     */
    private boolean isValidRequest(BookingRequest request) {

        if (request == null
                || request.getCustomerId() == null
                || request.getCustomerId().isBlank()
                || request.getEventId() == null
                || request.getEventId().isBlank()) {

            return false;
        }

        int quantity = request.getTicketQuantity();
        int price = request.getPricePerTicketInCents();

        return quantity >= 1
                && quantity <= 5
                && price > 0
                && price <= Integer.MAX_VALUE / quantity;
    }
}
