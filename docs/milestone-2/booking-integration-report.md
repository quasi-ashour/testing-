## Applying discounts to a booking

In Milestone 1, two tickets at 2,500 cents each always cost 5,000 cents.
In Milestone 2, the same booking can cost less depending on the customer's
type, orders in the past year and newsletter subscription. `DiscountCalculator`
returns a percentage. `BookingManager` applies it to the whole booking and
sends the final amount to the payment gateway.

For a regular customer who subscribes to the newsletter and has placed ten
orders, the discount is 15% (5% base + 3% regular + 2% newsletter + 5% loyalty).
That saves 750 cents. The test uses the real calculator and a mock gateway
to verify that the gateway receives 4,250 cents exactly once. It also checks
that the saved booking records 4,250 cents and is used for confirmation.
This would catch a bug where the customer pays the discounted price but the
booking still shows the full price.

### Keeping earlier requests working

In `4643f4e`, I restored the original four-argument constructor and added the 15%
payment test and boundary checks. This builds on the calculator
Obadah supplied in `b816de9` and the booking integration and 505-cent example
Faisal added in `e76d1b5`.

The original constructor assumes a new customer with no prior orders and no
newsletter subscription. The 5% base discount still applies. An 11-cent ticket
earns a discount of 0.55 cents, so the customer pays all 11 cents. At 20 cents
the discount reaches one whole cent and the customer pays 19 cents. These
cases check that the program drops fractional cents from the discount before
subtracting it. Rounding the final charge instead would give the wrong answer
for the 11-cent ticket.

The tests also check that invalid customer details stop the booking before
the system checks availability, takes payment or sends a confirmation.
