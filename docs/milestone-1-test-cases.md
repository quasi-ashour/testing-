# Milestone 1 Booking Test Cases

- Prepared by: Obadah Taha Al-Zuyood (2338998)
- Requirements: [Milestone 1 report, Sections 1, 2, and 4](templates/milestone-1-report.md)
- Scope: `BookingManager.book(BookingRequest request)` and its interactions with mocked dependencies.
- Status: Test design completed; Java/JUnit implementation, execution results, and commit evidence pending.
- AI assistance: ChatGPT helped draft these cases from the report. Team review and independent verification are pending.

## Common setup

For each test, pass fresh Mockito mocks for `IEventRepository`, `IPaymentGateway`, and `INotificationService` to the `BookingManager` constructor. Start with this valid request and change only the values listed for the case.

| Field | Value |
|---|---|
| `customerId` | `"customer-001"` |
| `eventId` | `"event-001"` |
| `ticketQuantity` | `2` |
| `pricePerTicketInCents` | `2500` |

Call `book(request)` once. Check the result and which services were called. Check that the repository received the requested event ID. For payment, check the exact amount in cents. For example, two tickets at 2500 cents each should lead to one charge of 5000 cents.

## TC-M1-01: Successful booking (M1-US1)

**Setup:** Have `isSoldOut("event-001")` return `false`. Set the payment mock to return `"txn-001"` for the expected charge in each row.

**Expected result:** `SUCCESS`, containing exactly `"txn-001"` from the gateway.

**Expected interactions, in order:**

1. Call `isSoldOut("event-001")` exactly once.
2. Call `processPayment(...)` exactly once with `ticketQuantity * pricePerTicketInCents` cents.
3. After payment succeeds, call `saveBooking(booking)` exactly once to record the paid booking.
4. After saving, call `sendConfirmation(...)` exactly once.

Run the case independently for each row below. Each row should produce a successful booking and the same four service calls. The expected charge is shown in the table.

| Variant | Quantity | Price per ticket (cents) | Expected charge (cents) | Purpose |
|---|---:|---:|---:|---|
| TC-M1-01a | 2 | 2500 | 5000 | Normal booking and exact multiplication |
| TC-M1-01b | 1 | 2500 | 2500 | Minimum allowed quantity (1 ticket) |
| TC-M1-01c | 5 | 2500 | 12500 | Maximum allowed quantity (5 tickets) |
| TC-M1-01d | 2 | 1 | 2 | Smallest positive integer price |

## TC-M1-02: Invalid request (M1-US2)

**Setup:** Use each row as a separate input to a JUnit 5 parameterized test. Change one field in the common request and leave the other three valid.

| Variant | Field | Invalid value | Rule covered |
|---|---|---|---|
| TC-M1-02a | `customerId` | `null` | Customer ID must not be null |
| TC-M1-02b | `customerId` | `""` | Customer ID must not be empty |
| TC-M1-02c | `customerId` | `" \t\n"` | Customer ID must not be whitespace-only |
| TC-M1-02d | `eventId` | `null` | Event ID must not be null |
| TC-M1-02e | `eventId` | `""` | Event ID must not be empty |
| TC-M1-02f | `eventId` | `" \t\n"` | Event ID must not be whitespace-only |
| TC-M1-02g | `ticketQuantity` | `0` | Quantity immediately below 1 |
| TC-M1-02h | `ticketQuantity` | `-1` | Negative quantity |
| TC-M1-02i | `ticketQuantity` | `6` | Quantity immediately above 5 |
| TC-M1-02j | `pricePerTicketInCents` | `0` | Price must be positive |
| TC-M1-02k | `pricePerTicketInCents` | `-1` | Negative price |

**Expected result for every row:** `INVALID_REQUEST`.

**Expected interactions:** Use `verifyNoInteractions(...)` on all three mocks. An invalid request should stop before even the availability check.

## TC-M1-03: Sold-out event (M1-US3)

**Setup:** Use the common request and have `isSoldOut("event-001")` return `true`.

**Expected result:** `SOLD_OUT`.

**Expected interactions:**

- `isSoldOut("event-001")`: exactly once.
- `saveBooking(...)`: never.
- Payment gateway and notification service: zero interactions.

## TC-M1-04: Failed payment (M1-US4)

**Setup:** Use the common request and have `isSoldOut("event-001")` return `false`. Set `processPayment(...)` to throw `PaymentFailedException` when the manager tries to charge `5000` cents.

**Expected result:** The manager catches `PaymentFailedException` and returns `PAYMENT_FAILED`.

**Expected interactions:**

- `isSoldOut("event-001")`: exactly once, before payment.
- `processPayment(...)`: exactly once with `5000` cents.
- `saveBooking(...)`: never.
- Notification service: zero interactions.

## Expected calls by scenario

| Requirement | Test case | Expected availability / payment / save / confirmation call counts |
|---|---|---|
| M1-US1 | TC-M1-01a through TC-M1-01d | 1 / 1 / 1 / 1 |
| M1-US2 | TC-M1-02a through TC-M1-02k | 0 / 0 / 0 / 0 |
| M1-US3 | TC-M1-03 | 1 / 0 / 0 / 0 |
| M1-US4 | TC-M1-04 | 1 / 1 / 0 / 0 |

These cases are ready for team review. Once the JUnit tests have been run, add the results and commit links.
