
package edu.course.booking;

import com.ticketbooking.CustomerType;

/**
 * Holds the information supplied by a customer
 * who wants to book tickets.
 */
public class BookingRequest {

    private final String customerId;
    private final String eventId;
    private final int ticketQuantity;
    private final int pricePerTicketInCents;

    private final CustomerType customerType;
    private final int totalOrdersInLastYear;
    private final boolean subscribedToNewsletter;

    /** Milestone 1 callers get the base discount for a new customer. */
    public BookingRequest(String customerId, String eventId, int ticketQuantity, int pricePerTicketInCents) {
        this(customerId, eventId, ticketQuantity, pricePerTicketInCents, CustomerType.NEW, 0, false);
    }

    public BookingRequest(
            String customerId,
            String eventId,
            int ticketQuantity,
            int pricePerTicketInCents,
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter) {

        this.customerId = customerId;
        this.eventId = eventId;
        this.ticketQuantity = ticketQuantity;
        this.pricePerTicketInCents = pricePerTicketInCents;
        this.customerType = customerType;
        this.totalOrdersInLastYear = totalOrdersInLastYear;
        this.subscribedToNewsletter = subscribedToNewsletter;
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

    public CustomerType getCustomerType() {
        return customerType;
    }

    public int getTotalOrdersInLastYear() {
        return totalOrdersInLastYear;
    }

    public boolean isSubscribedToNewsletter() {
        return subscribedToNewsletter;
    }
}
