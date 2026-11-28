package edu.course.booking;

/** Describes the outcome returned by BookingManager. */
public class BookingResult {
    public enum Status {
        SUCCESS,
        INVALID_REQUEST,
        SOLD_OUT
    }

    private final Status status;
    private final String transactionId;

    private BookingResult(Status status, String transactionId) {
        this.status = status;
        this.transactionId = transactionId;
    }

    public static BookingResult success(String transactionId) {
        return new BookingResult(Status.SUCCESS, transactionId);
    }

    public static BookingResult invalidRequest() {
        return new BookingResult(Status.INVALID_REQUEST, null);
    }

    public static BookingResult soldOut() {
        return new BookingResult(Status.SOLD_OUT, null);
    }

    public Status getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public boolean isSuccessful() {
        return status == Status.SUCCESS;
    }
}
