
package edu.course.booking;

import com.ticketbooking.CustomerType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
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

    // NEW customer, zero previous orders, no newsletter:
    // 5% base discount.
    private static final int TOTAL = 4750;

    @Mock
    private IEventRepository eventRepository;

    @Mock
    private IPaymentGateway paymentGateway;

    @Mock
    private INotificationService notificationService;

    private BookingManager manager;

    @BeforeEach
    void setUp() {
        manager = new BookingManager(
                paymentGateway,
                notificationService,
                eventRepository);
    }

    // M1-US1: successful booking with independently calculated final amounts.
    static Stream<Arguments> successfulRequests() {
        return Stream.of(
                Arguments.of("TC-M1-01a normal quantity", 2, 2500, 4750),
                Arguments.of("TC-M1-01b minimum quantity", 1, 2500, 2375),
                Arguments.of("TC-M1-01c maximum quantity", 5, 2500, 11875),
                Arguments.of("TC-M1-01d minimum positive price", 2, 1, 2)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successfulRequests")
    void successfulBookingChargesSavesAndNotifiesInOrder(
            String caseId,
            int quantity,
            int price,
            int expectedTotal) throws PaymentFailedException {

        BookingRequest request = validRequest(quantity, price);

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(expectedTotal))
                .thenReturn(TRANSACTION_ID);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.SUCCESS, result.getStatus());
        assertEquals(TRANSACTION_ID, result.getTransactionId());
        assertTrue(result.isSuccessful());

        ArgumentCaptor<Booking> savedBooking =
                ArgumentCaptor.forClass(Booking.class);

        InOrder order = inOrder(
                eventRepository,
                paymentGateway,
                notificationService);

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

        verifyNoMoreInteractions(
                eventRepository,
                paymentGateway,
                notificationService);
    }

    // M1-US3: sold-out event.
    @Test
    void soldOutEventStopsBeforePayment() {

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

    // M1-US2: invalid booking information.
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
            String caseId,
            String customerId,
            String eventId,
            int quantity,
            int price) {

        BookingRequest request = new BookingRequest(
                customerId,
                eventId,
                quantity,
                price,
                CustomerType.NEW,
                0,
                false);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());
        assertNull(result.getTransactionId());
        assertFalse(result.isSuccessful());

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService);
    }

    @Test
    void nullRequestStopsBeforeAnyDependency() {

        BookingResult result = manager.book(null);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService);
    }

    @Test
    void unrepresentableTotalStopsBeforeAnyDependency() {

        BookingRequest request = validRequest(5, Integer.MAX_VALUE);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.INVALID_REQUEST, result.getStatus());

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService);
    }

    // M1-US4: failed payment.
    @Test
    void failedPaymentStopsBeforeSavingAndConfirmation()
            throws PaymentFailedException {

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);

        when(paymentGateway.processPayment(TOTAL))
                .thenThrow(new PaymentFailedException("Payment declined"));

        BookingResult result = manager.book(validRequest());

        assertPaymentFailedAndNoBooking(result);
    }

    @ParameterizedTest(name = "Invalid transaction ID [{index}]")
    @NullAndEmptySource
    @ValueSource(strings = {" \t\n"})
    void missingTransactionIdDoesNotSaveOrNotify(String transactionId)
            throws PaymentFailedException {

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);

        when(paymentGateway.processPayment(TOTAL))
                .thenReturn(transactionId);

        BookingResult result = manager.book(validRequest());

        assertPaymentFailedAndNoBooking(result);
    }

    // M2: required discount integration test.
    // 505 cents with a 7% discount:
    // discount = 505 * 7 / 100 = 35 cents.
    // final payment = 505 - 35 = 470 cents.
    @Test
    void discountedFinalAmountIsPassedToPaymentGateway()
            throws PaymentFailedException {

        BookingRequest request = new BookingRequest(
                CUSTOMER_ID,
                EVENT_ID,
                1,
                505,
                CustomerType.NEW,
                0,
                true);

        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);

        when(paymentGateway.processPayment(470))
                .thenReturn(TRANSACTION_ID);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.SUCCESS, result.getStatus());
        assertEquals(TRANSACTION_ID, result.getTransactionId());

        ArgumentCaptor<Booking> savedBooking =
                ArgumentCaptor.forClass(Booking.class);

        InOrder order = inOrder(
                eventRepository,
                paymentGateway,
                notificationService);

        order.verify(eventRepository).isSoldOut(EVENT_ID);
        order.verify(paymentGateway).processPayment(470);
        order.verify(eventRepository).saveBooking(savedBooking.capture());

        Booking booking = savedBooking.getValue();

        assertEquals(470, booking.getTotalAmountInCents());

        order.verify(notificationService).sendConfirmation(booking);

        verifyNoMoreInteractions(
                eventRepository,
                paymentGateway,
                notificationService);
    }

    @Test
    void regularSubscriberWithTenOrdersPaysFifteenPercentLess() throws PaymentFailedException {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, 2, 2500,
                CustomerType.REGULAR, 10, true);
        // The base, membership, newsletter and loyalty discounts add up to 15% of 5,000 cents.
        when(paymentGateway.processPayment(4250)).thenReturn(TRANSACTION_ID);

        BookingResult result = manager.book(request);

        assertEquals(BookingResult.Status.SUCCESS, result.getStatus());
        verify(paymentGateway).processPayment(4250);
        verifyNoMoreInteractions(paymentGateway);
        ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
        verify(eventRepository).saveBooking(saved.capture());
        assertEquals(4250, saved.getValue().getTotalAmountInCents());
        verify(notificationService).sendConfirmation(saved.getValue());
    }

    static Stream<Arguments> invalidDiscountProfiles() {
        return Stream.of(
                Arguments.of(null, 0),
                Arguments.of(CustomerType.REGULAR, -1),
                Arguments.of(CustomerType.NEW, 10),
                Arguments.of(CustomerType.NEW, 11));
    }

    @ParameterizedTest
    @MethodSource("invalidDiscountProfiles")
    void invalidCustomerDetailsStopBookingBeforeAvailabilityCheck(CustomerType type, int orders) {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, QUANTITY, PRICE,
                type, orders, false);

        assertEquals(BookingResult.Status.INVALID_REQUEST, manager.book(request).getStatus());
        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "10, 10", "11, 11", "20, 19", "2147483647, 2040109465"})
    void originalRequestGetsFivePercentOffInWholeCents(int price, int expectedCharge)
            throws PaymentFailedException {
        BookingRequest request = new BookingRequest(CUSTOMER_ID, EVENT_ID, 1, price);
        when(paymentGateway.processPayment(expectedCharge)).thenReturn(TRANSACTION_ID);

        assertEquals(BookingResult.Status.SUCCESS, manager.book(request).getStatus());
        verify(paymentGateway).processPayment(expectedCharge);
    }

    private void assertPaymentFailedAndNoBooking(BookingResult result)
            throws PaymentFailedException {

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
        return validRequest(QUANTITY, PRICE);
    }

    private BookingRequest validRequest(int quantity, int price) {
        return new BookingRequest(
                CUSTOMER_ID,
                EVENT_ID,
                quantity,
                price,
                CustomerType.NEW,
                0,
                false);
    }
}
