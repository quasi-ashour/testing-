
package com.ticketbooking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator =
            new DiscountCalculator();

    // Six core constrained pair-wise cases: PW01-PW06.
    @ParameterizedTest(name = "PW0{index}: type={0}, orders={1}, newsletter={2} => {3}%")
    @CsvSource({
        "NEW, 0, false, 5",
        "NEW, 5, true, 7",
        "REGULAR, 9, true, 10",
        "REGULAR, 10, false, 13",
        "PREMIUM, 5, false, 10",
        "PREMIUM, 10, true, 15"
    })
    @DisplayName("PW01-PW06: Feasible pair-wise combinations return expected discount")
    void coversFeasiblePairs(
            CustomerType customerType,
            int orders,
            boolean newsletter,
            int expected) {

        assertEquals(expected,
                calculator.calculateDiscount(
                        customerType, orders, newsletter));
    }

    // Complementary focused tests: F01-F08.

    @Test
    @DisplayName("F01: Negative order count throws IllegalArgumentException")
    void rejectsNegativeOrders() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.REGULAR, -1, false));
        assertEquals("Order count must not be negative.", ex.getMessage());
    }

    @Test
    @DisplayName("F02: Null customerType throws IllegalArgumentException")
    void rejectsNullCustomerType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        null, 0, false));
        assertEquals("Customer type must not be null.", ex.getMessage());
    }

    @Test
    @DisplayName("F03: Infeasible NEW customer with 10 orders (non-subscriber) throws IllegalArgumentException")
    void rejectsNewLoyalNonSubscriber() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, false));
        assertEquals("NEW customers cannot have 10 or more orders in the last year.", ex.getMessage());
    }

    @Test
    @DisplayName("F04: Infeasible NEW customer with 10 orders (subscriber) throws IllegalArgumentException")
    void rejectsNewLoyalSubscriber() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, true));
        assertEquals("NEW customers cannot have 10 or more orders in the last year.", ex.getMessage());
    }

    @Test
    @DisplayName("F05: REGULAR loyal subscriber reaches exact 15% at 10-order boundary")
    void reachesFifteenAtLoyaltyBoundary() {
        assertEquals(15,
                calculator.calculateDiscount(
                        CustomerType.REGULAR, 10, true));
    }

    @Test
    @DisplayName("F06: PREMIUM loyal subscriber above threshold is capped at 15%")
    void capsPremiumLoyalSubscriberAboveThreshold() {
        assertEquals(15,
                calculator.calculateDiscount(
                        CustomerType.PREMIUM, 11, true));
    }

    @Test
    @DisplayName("F07: NEW customer at upper valid boundary (9 orders) succeeds without exception")
    void allowsNewCustomerAtUpperValidOrderBoundary() {
        assertEquals(5,
                calculator.calculateDiscount(
                        CustomerType.NEW, 9, false));
        assertEquals(7,
                calculator.calculateDiscount(
                        CustomerType.NEW, 9, true));
    }

    @Test
    @DisplayName("F08: PREMIUM non-subscriber transitions from 10% (9 orders) to exact 15% (10 orders)")
    void verifiesPremiumLoyaltyBoundaryWithoutNewsletterCap() {
        assertEquals(10,
                calculator.calculateDiscount(
                        CustomerType.PREMIUM, 9, false));
        assertEquals(15,
                calculator.calculateDiscount(
                        CustomerType.PREMIUM, 10, false));
    }
}