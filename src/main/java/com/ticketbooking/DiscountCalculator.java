package com.ticketbooking;

/**
 * Calculates a customer's booking discount according to the Milestone 2 rules.
 *
 * Rules:
 * - Every valid customer receives a 5% base discount.
 * - Newsletter subscribers receive an additional 2%.
 * - Customer-type bonus: NEW 0%, REGULAR 3%, PREMIUM 5%.
 * - Customers with at least 10 orders receive an additional 5% loyalty bonus.
 * - NEW customers with at least 10 orders are an infeasible combination.
 * - The final discount is capped at 15%.
 */
public class DiscountCalculator {

    private static final int BASE_DISCOUNT = 5;
    private static final int NEWSLETTER_BONUS = 2;
    private static final int LOYALTY_BONUS = 5;
    private static final int MAX_DISCOUNT = 15;
    private static final int LOYALTY_ORDER_THRESHOLD = 10;

    /**
     * Calculates the final discount as an integer percentage.
     *
     * @param customerType customer category; must not be null
     * @param totalOrdersInLastYear number of orders placed in the last year; must be non-negative
     * @param subscribedToNewsletter whether the customer subscribes to the newsletter
     * @return discount percentage between 0 and 15 inclusive
     * @throws IllegalArgumentException if customerType is null, order count is negative,
     *                                  or a NEW customer has 10 or more orders
     */
    public int calculateDiscount(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter) {

        validateInputs(customerType, totalOrdersInLastYear);

        int discount = BASE_DISCOUNT;

        if (subscribedToNewsletter) {
            discount += NEWSLETTER_BONUS;
        }

        discount += customerTypeBonus(customerType);

        if (totalOrdersInLastYear >= LOYALTY_ORDER_THRESHOLD) {
            discount += LOYALTY_BONUS;
        }

        return Math.min(discount, MAX_DISCOUNT);
    }

    private void validateInputs(CustomerType customerType, int totalOrdersInLastYear) {
        if (customerType == null) {
            throw new IllegalArgumentException("Customer type must not be null.");
        }

        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("Order count must not be negative.");
        }

        if (customerType == CustomerType.NEW
                && totalOrdersInLastYear >= LOYALTY_ORDER_THRESHOLD) {
            throw new IllegalArgumentException(
                    "NEW customers cannot have 10 or more orders in the last year.");
        }
    }

    private int customerTypeBonus(CustomerType customerType) {
        return switch (customerType) {
            case NEW -> 0;
            case REGULAR -> 3;
            case PREMIUM -> 5;
        };
    }
}
