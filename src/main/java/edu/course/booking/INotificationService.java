package edu.course.booking;

/** Boundary for sending a booking confirmation to the customer. */
public interface INotificationService {
    void sendConfirmation(Booking booking);
}
