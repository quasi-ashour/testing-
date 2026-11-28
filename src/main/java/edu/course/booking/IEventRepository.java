package edu.course.booking;

/** Boundary for checking event availability and recording successful bookings. */
public interface IEventRepository {
    boolean isSoldOut(String eventId);

    void saveBooking(Booking booking);
}
