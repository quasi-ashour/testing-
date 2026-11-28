package edu.course.booking;

/**
 * Holds the information supplied by a customer who wants to book tickets.
 * Validation is performed by BookingManager so invalid requests can be
 * rejected before any external dependency is used.
 */
public class BookingRequest {
    private final String customerId;
    private final String eventId;
    private final int ticketQuantity;
    private final int pricePerTicketInCents;

    public BookingRequest(
            String customerId,
            String eventId,
            int ticketQuantity,
            int pricePerTicketInCents) {
        this.customerId = customerId;
        this.eventId = eventId;
        this.ticketQuantity = ticketQuantity;
        this.pricePerTicketInCents = pricePerTicketInCents;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getEventId() {
        return eventId;
    }

    public int getTicketQuantity() {
        return ticketQuantity;
    }

    public int getPricePerTicketInCents() {
        return pricePerTicketInCents;
    }
}
