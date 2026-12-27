
package com.ticketbooking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator =
            new DiscountCalculator();

    // Six core constrained pair-wise cases: PW01-PW06.
    @ParameterizedTest
    @CsvSource({
        "NEW, 0, false, 5",
        "NEW, 5, true, 7",
        "REGULAR, 9, true, 10",
        "REGULAR, 10, false, 13",
        "PREMIUM, 5, false, 10",
        "PREMIUM, 10, true, 15"
    })
    void coversFeasiblePairs(
            CustomerType customerType,
            int orders,
            boolean newsletter,
            int expected) {

        assertEquals(expected,
                calculator.calculateDiscount(
                        customerType, orders, newsletter));
    }

    // Six complementary focused tests: F01-F06.

    @Test
    void rejectsNegativeOrders() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.REGULAR, -1, false));
    }

    @Test
    void rejectsNullCustomerType() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        null, 0, false));
    }

    @Test
    void rejectsNewLoyalNonSubscriber() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, false));
    }

    @Test
    void rejectsNewLoyalSubscriber() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, true));
    }

    @Test
    void reachesFifteenAtLoyaltyBoundary() {
        assertEquals(15,
                calculator.calculateDiscount(
                        CustomerType.REGULAR, 10, true));
    }

    @Test
    void capsPremiumLoyalSubscriberAboveThreshold() {
        assertEquals(15,
                calculator.calculateDiscount(
                        CustomerType.PREMIUM, 11, true));
    }
}
