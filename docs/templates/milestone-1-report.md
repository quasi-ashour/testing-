# Milestone 1 report supplement

See the [Milestone 1 report](report.pdf) for the booking design, requirements, TDD commits and discussion of mocking.

- Group number:
- Revision reviewed: `18aba812b6e2b830f738be37f862ae3e12da92e6`
- Final submission commit:

## 1. System and Test Scope

In this milestone, we focus on what happens when a customer tries to book tickets for an event. The system checks the request, makes sure the event is still available, and calculates how much to charge. Once the payment succeeds, it records the booking and sends a confirmation.

Our tests focus on the booking logic. We use test doubles for the event repository, payment gateway, and notification service so we can control what happens in each scenario. A user interface, a real database, and live payment or messaging services are outside the scope of this milestone.

### Booking request requirements

A `BookingRequest` contains four fields.

| Field | Requirement |
|---|---|
| `customerId` | Identifies the customer. The value must contain at least one non-whitespace character. A null, empty, or blank value makes the request invalid. |
| `eventId` | Identifies the event. The same rule applies as for `customerId`. |
| `ticketQuantity` | The customer can request 1 to 5 tickets per booking. Both 1 and 5 are valid. |
| `pricePerTicketInCents` | The price of one ticket must be a positive integer in cents. |

We calculate the total by multiplying `ticketQuantity` by `pricePerTicketInCents`. For example, if a customer books 2 tickets at 2,500 cents each, the amount passed to the payment gateway must be 5,000 cents.

### Required booking behavior

| ID | Scenario | Expected behavior |
|---|---|---|
| M1-US1 | Successful booking | For a valid request, check the event’s availability once. If it is available, charge the calculated total once. After payment succeeds, save the booking once, send one confirmation, and return a successful result containing the transaction ID from the payment gateway. |
| M1-US2 | Invalid request | Reject the request as soon as a validation rule fails. The system must make zero calls to the event repository, payment gateway, and notification service. This includes the availability check. |
| M1-US3 | Sold-out event | For a valid request, check availability once. If the event is sold out, return a sold-out result. Stop before charging the customer, saving a booking, or sending a confirmation. |
| M1-US4 | Failed payment | For a valid request and an available event, check availability once and attempt payment once. If payment fails, return a payment-failure result. Stop before saving the booking or sending a confirmation. |

## 2. Milestone 1: Design and Testability

`BookingRequest` holds the information the customer submits. `BookingManager` uses that information to decide whether the booking can go ahead. It handles validation and the total calculation itself, then uses three interfaces for the steps that involve another service.

| Interface | How `BookingManager` uses it |
|---|---|
| `IEventRepository` | Calls `isSoldOut(eventId)` to check availability. After a successful payment, it calls `saveBooking(booking)` to record the paid booking. For this milestone, calling `saveBooking` is enough to record it. |
| `IPaymentGateway` | Calls `processPayment(...)` with the total amount in cents. A successful payment returns a nonblank transaction ID. In our proposed design, a failed payment raises `PaymentFailedException`. |
| `INotificationService` | Calls `sendConfirmation(...)` after the paid booking has been saved. |

### What the booking method returns

We propose `BookingResult book(BookingRequest request)` as the entry point. This gives the caller one place to submit a request and check its outcome.

| Situation | What the caller receives |
|---|---|
| The booking succeeds | `SUCCESS` with the transaction ID returned by the payment gateway. |
| A request field is invalid | `INVALID_REQUEST`. |
| The event is sold out | `SOLD_OUT`. |
| The gateway raises `PaymentFailedException` | `BookingManager` catches the exception and returns `PAYMENT_FAILED`. |

### How the design supports testing

We pass the event repository, payment gateway, and notification service into the `BookingManager` constructor. This lets us supply Mockito mocks when we test. For example, we can make the repository report that an event is sold out, call `book` with a valid request, and check that the result is `SOLD_OUT`. We can also verify that the manager checked the event exactly once and stopped before calling payment, saving, or confirmation. That checks both what the customer is told and what the system actually does.

## Test cases and recorded results

The [written test cases](../milestone-1-test-cases.md) account for 17 booking test executions. Four cover successful purchases, including orders for one and five tickets and a ticket price of one cent. Eleven change one invalid field at a time. The last two cover a sold-out event and a declined payment.

For the two-ticket example, we expect a charge of 5,000 cents. We also inspect the booking passed to `saveBooking` and check that the notification service receives that same booking. This catches a mistake that checking the payment alone would miss, such as charging 5,000 cents but recording only 2,500.

Five additional executions cover a missing request, a total too large for the gateway’s Java `int`, and three unusable transaction IDs (null, empty and whitespace-only). The manager rejects an amount that would overflow before contacting the gateway.

The [implementation notes](../milestone-1-implementation-notes.md) record 13 errors in the first failing TDD run and four in the second. The [team’s verification log](Milestone-1-TDD-Git-and-AI-Conversation-Log.md) records the final clean run: **22 booking tests and four starter tests passed, with zero failures, errors or skips.**

## 5. Milestone 2: Input Space Model

Reserved for Milestone 2.

## 6. Constraints and Infeasible Combinations

Reserved for Milestone 2.

## 7. Pair-Wise Test Set

Reserved for Milestone 2.

## 8. Limitation of Pair-Wise Testing

Reserved for Milestone 2.

## 9. Team Contribution Matrix

| No. | Team member | Work completed | Evidence |
|---:|---|---|---|
| 1 | Ahmad Hisham Abdullah | Defined the request rules and expected outcomes for the four booking scenarios. Documented the manager’s responsibilities and how each dependency can be replaced in a test. | `3db0677`, `ca22471` |
| 2 | Obadah Taha Al-Zuyood | Wrote the [booking test cases](../milestone-1-test-cases.md), including boundary values, expected charges and which services should be called in each scenario. | `4b7f98c` |
| 3 | Faisal Mo'tasem Khasawneh | Added the booking classes and service interfaces. His implementation branch also contains a separate JUnit test revision. He merged the TDD evidence into the team’s main branch. | `7511f41`, `3300547` (implementation branch), PR #2 (`33574fc`) |
| 4 | Qusai Mohammed Ashour | Added the report PDF, updated the AI use log and documented how the TDD commits were transferred and how the tests were checked. | `581b584`, `fe243c5`, `0113727` |

## Appendix A. AI Use Declaration and Log

We used ChatGPT to organize our requirements, write and debug booking tests, fix how the code handled invalid requests and failed payments, and help with Git and this report. We checked the booking changes by replaying both TDD cycles and running the full test suite. All 26 tests passed.

[Implementation notes](../milestone-1-implementation-notes.md) · [Verification log](Milestone-1-TDD-Git-and-AI-Conversation-Log.md)
