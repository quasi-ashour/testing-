# How discounts affect a booking

Suppose a regular customer buys two tickets at 2,500 cents each. They subscribe
to the newsletter and placed 10 orders last year. They get 5% by default, 3%
for being a regular customer, 2% for the newsletter and 5% for loyalty.
That takes 750 cents off the 5,000-cent subtotal. The gateway charges 4,250
cents, and the booking sent for confirmation records that same amount.

## What happens to a fraction of a cent?

Section 7.1 says to drop the fractional part of the discount before subtracting
it. For example, 7% of 505 cents is 35.35 cents. We take 35 cents off, so the
customer pays 470 cents. At 5%, an 11-cent ticket still costs 11 cents because
the discount is less than one cent.

## What happens to older requests?

The original four-argument `BookingRequest` constructor assumes a new customer
with no previous orders and no newsletter subscription. That gives them the
5% base discount. Callers who know the customer's details can pass all three
values to the extended constructor.

If the calculator rejects the customer details, `BookingManager` returns
`INVALID_REQUEST` before checking availability or taking payment.
