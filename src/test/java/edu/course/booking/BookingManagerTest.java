package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingManagerTest {
    private static final String CUSTOMER_ID = "customer-001";
    private static final String EVENT_ID = "event-001";
    private static final String TRANSACTION_ID = "txn-001";

    @Mock
    private IPaymentGateway paymentGateway;

    @Mock
    private INotificationService notificationService;

    @Mock
    private IEventRepository eventRepository;

    private BookingManager bookingManager;

    @BeforeEach
    void setUp() {
        bookingManager = new BookingManager(paymentGateway, notificationService, eventRepository);
    }

    // M1-US1: Successful booking
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "TC-M1-01a, 2, 2500, 5000",
            "TC-M1-01b, 1, 2500, 2500",
            "TC-M1-01c, 5, 2500, 12500",
            "TC-M1-01d, 2, 1, 2"
    })
    void returnsSuccessForValidRequest(String caseId, int ticketQuantity,
            int pricePerTicketInCents, int expectedTotalAmountInCents) throws PaymentFailedException {
        BookingRequest request = new BookingRequest(
                CUSTOMER_ID, EVENT_ID, ticketQuantity, pricePerTicketInCents);

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(expectedTotalAmountInCents)).thenReturn(TRANSACTION_ID);

        BookingResult result = bookingManager.book(request);

        assertEquals(BookingResult.Status.SUCCESS, result.getStatus());
        assertEquals(TRANSACTION_ID, result.getTransactionId());
        assertTrue(result.isSuccessful());

        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        InOrder order = inOrder(eventRepository, paymentGateway, notificationService);

        order.verify(eventRepository).isSoldOut(EVENT_ID);
        order.verify(paymentGateway).processPayment(expectedTotalAmountInCents);
        order.verify(eventRepository).saveBooking(bookingCaptor.capture());

        Booking booking = bookingCaptor.getValue();
        assertEquals(CUSTOMER_ID, booking.getCustomerId());
        assertEquals(EVENT_ID, booking.getEventId());
        assertEquals(ticketQuantity, booking.getTicketQuantity());
        assertEquals(pricePerTicketInCents, booking.getPricePerTicketInCents());
        assertEquals(expectedTotalAmountInCents, booking.getTotalAmountInCents());
        assertEquals(TRANSACTION_ID, booking.getTransactionId());

        order.verify(notificationService).sendConfirmation(booking);
        verifyNoMoreInteractions(eventRepository, paymentGateway, notificationService);
    }

    // M1-US2: Invalid request
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void returnsInvalidRequestForInvalidInput(String caseId, String customerId, String eventId,
            int ticketQuantity, int pricePerTicketInCents) {
        BookingRequest request = new BookingRequest(
                customerId, eventId, ticketQuantity, pricePerTicketInCents);

        BookingResult result = bookingManager.book(request);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("TC-M1-02a", null, EVENT_ID, 2, 2500),
                Arguments.of("TC-M1-02b", "", EVENT_ID, 2, 2500),
                Arguments.of("TC-M1-02c", " \t\n", EVENT_ID, 2, 2500),
                Arguments.of("TC-M1-02d", CUSTOMER_ID, null, 2, 2500),
                Arguments.of("TC-M1-02e", CUSTOMER_ID, "", 2, 2500),
                Arguments.of("TC-M1-02f", CUSTOMER_ID, " \t\n", 2, 2500),
                Arguments.of("TC-M1-02g", CUSTOMER_ID, EVENT_ID, 0, 2500),
                Arguments.of("TC-M1-02h", CUSTOMER_ID, EVENT_ID, -1, 2500),
                Arguments.of("TC-M1-02i", CUSTOMER_ID, EVENT_ID, 6, 2500),
                Arguments.of("TC-M1-02j", CUSTOMER_ID, EVENT_ID, 2, 0),
                Arguments.of("TC-M1-02k", CUSTOMER_ID, EVENT_ID, 2, -1)
        );
    }

    // M1-US3: Sold-out event (TC-M1-03)
    @Test
    void returnsSoldOutForSoldOutEvent() {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, 2, 2500);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(true);

        BookingResult result = bookingManager.book(request);

        assertEquals(BookingResult.Status.SOLD_OUT, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        verify(eventRepository).isSoldOut(EVENT_ID);
        verify(eventRepository, never()).saveBooking(any(Booking.class));
        verifyNoMoreInteractions(eventRepository);
        verifyNoInteractions(paymentGateway, notificationService);
    }

    // M1-US4: Failed payment (TC-M1-04)
    @Test
    void returnsPaymentFailedWhenPaymentFails() throws PaymentFailedException {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, 2, 2500);

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(5000))
                .thenThrow(new PaymentFailedException("Payment failed."));

        BookingResult result = bookingManager.book(request);

        assertEquals(BookingResult.Status.PAYMENT_FAILED, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        InOrder order = inOrder(eventRepository, paymentGateway);
        order.verify(eventRepository).isSoldOut(EVENT_ID);
        order.verify(paymentGateway).processPayment(5000);

        verify(eventRepository, never()).saveBooking(any(Booking.class));
        verifyNoMoreInteractions(eventRepository, paymentGateway);
        verifyNoInteractions(notificationService);
    }
}
