package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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

    private BookingRequest validRequest() {
        return new BookingRequest(CUSTOMER_ID, EVENT_ID, QUANTITY, PRICE);
    }
}
