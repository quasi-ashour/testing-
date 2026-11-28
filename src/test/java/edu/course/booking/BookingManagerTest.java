package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingManagerTest {
    private static final String CUSTOMER_ID = "customer-001";
    private static final String EVENT_ID = "event-001";
    private static final String TRANSACTION_ID = "txn-001";
    private static final int QUANTITY = 2;
    private static final int PRICE = 2500;
    private static final int TOTAL = 5000;

    @Mock
    private IEventRepository eventRepository;
    @Mock
    private IPaymentGateway paymentGateway;
    @Mock
    private INotificationService notificationService;

    private BookingManager manager;

    @BeforeEach
    void setUp() {
        manager = new BookingManager(paymentGateway, notificationService, eventRepository);
    }

    // M1-US1: each row has an independent, explicitly calculated expected charge.
    static Stream<Arguments> successfulRequests() {
        return Stream.of(
                Arguments.of("TC-M1-01a normal quantity", 2, 2500, 5000),
                Arguments.of("TC-M1-01b minimum quantity", 1, 2500, 2500),
                Arguments.of("TC-M1-01c maximum quantity", 5, 2500, 12500),
                Arguments.of("TC-M1-01d minimum positive price", 2, 1, 2)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successfulRequests")
    void successfulBookingChargesSavesAndNotifiesInOrder(
            String caseId, int quantity, int price, int expectedTotal) throws PaymentFailedException {
        // Arrange
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, quantity, price);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(expectedTotal)).thenReturn(TRANSACTION_ID);

        // Act
        BookingResult result = manager.book(request);

        // Assert both what the caller sees and what the dependencies receive.
        assertEquals(BookingResult.Status.SUCCESS, result.getStatus());
        assertEquals(TRANSACTION_ID, result.getTransactionId());
        assertTrue(result.isSuccessful());

        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        InOrder order = inOrder(eventRepository, paymentGateway, notificationService);
        order.verify(eventRepository).isSoldOut(EVENT_ID);
        order.verify(paymentGateway).processPayment(expectedTotal);
        order.verify(eventRepository).saveBooking(savedBooking.capture());

        Booking booking = savedBooking.getValue();
        assertNotNull(booking);
        assertAll("saved booking details",
                () -> assertEquals(CUSTOMER_ID, booking.getCustomerId()),
                () -> assertEquals(EVENT_ID, booking.getEventId()),
                () -> assertEquals(quantity, booking.getTicketQuantity()),
                () -> assertEquals(price, booking.getPricePerTicketInCents()),
                () -> assertEquals(expectedTotal, booking.getTotalAmountInCents()),
                () -> assertEquals(TRANSACTION_ID, booking.getTransactionId()));

        order.verify(notificationService).sendConfirmation(booking);
        // Global check also rejects extra or earlier calls not caught by order alone.
        verifyNoMoreInteractions(eventRepository, paymentGateway, notificationService);
    }

    // M1-US3: TC-M1-03
    @Test
    void soldOutEventStopsBeforePayment() throws PaymentFailedException {
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(true);

        BookingResult result = manager.book(validRequest());

        assertEquals(BookingResult.Status.SOLD_OUT, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        verify(eventRepository).isSoldOut(EVENT_ID);
        verify(eventRepository, never()).saveBooking(any(Booking.class));
        verifyNoMoreInteractions(eventRepository);
        verifyNoInteractions(paymentGateway, notificationService);
    }

    // M1-US2: one invalid field at a time; all other fields remain valid.
    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("TC-M1-02a null customer ID", null, EVENT_ID, QUANTITY, PRICE),
                Arguments.of("TC-M1-02b empty customer ID", "", EVENT_ID, QUANTITY, PRICE),
                Arguments.of("TC-M1-02c blank customer ID", " \t\n", EVENT_ID, QUANTITY, PRICE),
                Arguments.of("TC-M1-02d null event ID", CUSTOMER_ID, null, QUANTITY, PRICE),
                Arguments.of("TC-M1-02e empty event ID", CUSTOMER_ID, "", QUANTITY, PRICE),
                Arguments.of("TC-M1-02f blank event ID", CUSTOMER_ID, " \t\n", QUANTITY, PRICE),
                Arguments.of("TC-M1-02g quantity zero", CUSTOMER_ID, EVENT_ID, 0, PRICE),
                Arguments.of("TC-M1-02h negative quantity", CUSTOMER_ID, EVENT_ID, -1, PRICE),
                Arguments.of("TC-M1-02i quantity above limit", CUSTOMER_ID, EVENT_ID, 6, PRICE),
                Arguments.of("TC-M1-02j price zero", CUSTOMER_ID, EVENT_ID, QUANTITY, 0),
                Arguments.of("TC-M1-02k negative price", CUSTOMER_ID, EVENT_ID, QUANTITY, -1)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void invalidRequestStopsBeforeAnyDependency(
            String caseId, String customerId, String eventId, int quantity, int price)
            throws PaymentFailedException {
        BookingRequest request = new BookingRequest(customerId, eventId, quantity, price);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());
        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    // Supplemental defensive case: no request object.
    @Test
    void nullRequestStopsBeforeAnyDependency() throws PaymentFailedException {
        BookingResult result = manager.book(null);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());
        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    // Supplemental: the existing gateway accepts int cents, so overflow is rejected.
    @Test
    void unrepresentableTotalStopsBeforeAnyDependency() throws PaymentFailedException {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, 5, Integer.MAX_VALUE);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());
        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    // M1-US4: TC-M1-04
    @Test
    void failedPaymentStopsBeforeSavingAndConfirmation() throws PaymentFailedException {
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(TOTAL))
                .thenThrow(new PaymentFailedException("Payment declined"));

        BookingResult result = manager.book(validRequest());

        assertPaymentFailedAndNoBooking(result);
    }

    // Supplemental: a gateway's "successful" response must contain a nonblank ID.
    @ParameterizedTest(name = "Invalid transaction ID [{index}]")
    @NullAndEmptySource
    @ValueSource(strings = {" \t\n"})
    void missingTransactionIdDoesNotSaveOrNotify(String transactionId) throws PaymentFailedException {
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(TOTAL)).thenReturn(transactionId);

        BookingResult result = manager.book(validRequest());

        assertPaymentFailedAndNoBooking(result);
    }

    private void assertPaymentFailedAndNoBooking(BookingResult result) throws PaymentFailedException {
        assertEquals(BookingResult.Status.PAYMENT_FAILED, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        InOrder order = inOrder(eventRepository, paymentGateway);
        order.verify(eventRepository).isSoldOut(EVENT_ID);
        order.verify(paymentGateway).processPayment(TOTAL);
        verify(eventRepository, never()).saveBooking(any(Booking.class));
        verifyNoMoreInteractions(eventRepository, paymentGateway);
        verifyNoInteractions(notificationService);
    }

    private BookingRequest validRequest() {
        return new BookingRequest(CUSTOMER_ID, EVENT_ID, QUANTITY, PRICE);
    }
}
