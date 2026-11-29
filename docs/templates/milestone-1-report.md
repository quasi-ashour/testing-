# Software Testing Semester Project Report

## Cover Information

- Course: Software Testing
- Milestone: Milestone 1
- Group number: 
- Student names and IDs:
  1. Ahmad Hisham Abdullah  2145341
  2. Qusai Mohammed Ashour  2332531
  3. Faisal Mo'tasem Khasawneh  2146703  
  4. Obadah Taha Al-Zuyood 2338998
- Repository URL: https://github.com/quasi-ashour/testing-
- Final commit hash: 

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

## 3. Milestone 1: TDD Evidence

The two behaviors below are examples. Use the behaviors the team actually develops through TDD and enter their commit hashes.

### Behavior 1

- Red commit:
- Green commit:
- Refactor commit, if applicable:
- Short explanation:

### Behavior 2

- Red commit:
- Green commit:
- Refactor commit, if applicable:
- Short explanation:

## 4. Limitation of Mocking

One risk is that our tests can pass even if we charge the wrong amount. For example, suppose two tickets cost 2,500 cents each. If we set up the payment mock to approve any amount and only check that the booking succeeds, the test could still pass if the system charges 2,500 cents for both tickets. To catch that mistake, the test should verify that the payment gateway received exactly 5,000 cents.

## 5. Milestone 2: Input Space Model

Identify the characteristics, blocks, and boundaries. Show that the blocks are disjoint and complete.

## 6. Constraints and Infeasible Combinations

Document the required constraints and explain how invalid inputs are handled.

## 7. Pair-Wise Test Set

Present the final feasible rows and briefly justify pair coverage and removed redundancy.

## 8. Limitation of Pair-Wise Testing

Provide one concise, technically accurate limitation.

## 9. Team Contribution Matrix

| No. | Team member | Responsibility | Work completed | Evidence |
|---:|---|---|---|---|
| 1 | Ahmad Hisham Abdullah | Project design and requirements | Documented the booking requirements and acceptance criteria for all four scenarios. Designed the `BookingManager` workflow and defined how it uses the event repository, payment gateway, and notification service so each scenario can be tested in isolation. | Commit: Creating project design and requirements  |
| 2 | Obadah Taha Al-Zuyood| Write test cases | Documented test cases for successful booking, invalid requests, sold-out events, and failed payments, including input validation, boundary values, exact payment amounts, expected results, and dependency call counts/order. See [Milestone 1 test cases](../milestone-1-test-cases.md). Test implementation and execution are pending. | Commit evidence pending |
| 3 | Faisal Mo'tasem Khasawneh  | Implement tests in Java and JUnit | To be added | Commit or pull request to be added |
| 4 | Qusai Mohammed Ashour | Run tests and prepare documentation and reports | To be added | Commit or pull request to be added |
## Appendix A. AI Use Log

- Tool used : ChatGPT
- Assistance received : Helped organize the Milestone 1 booking requirements and design
- Team verification : To be written
