# Milestone 1 — Java/JUnit implementation handoff (Part 3)

## Scope and source

- Instructor specification: Software_Testing_Project.pdf, Sections 6.1–6.4, previously supplied by the team.
- Test design: [milestone-1-test-cases.md](milestone-1-test-cases.md), main commit `4b7f98c` by Obadah.
- Existing implementation: remote branch `m1-booking-implementation`, commit `7511f41`, merged into a **local** branch `m1-junit-tests`.
- Test contract: use the report's four result statuses, including `INVALID_REQUEST` and `PAYMENT_FAILED`. The existing production branch threw exceptions for these two situations, so focused fixes were made after running the new tests.
- Part 4's official report, contribution confirmations, final repository hash and submission are still the team's responsibility. Milestone 2 is out of scope.

## 1. Files

All production files are in `src/main/java/edu/course/booking/`.

| File | Purpose |
|---|---|
| BookingRequest.java | Stores customer ID, event ID, quantity, and price in cents. |
| Booking.java | Represents the saved booking, including transaction ID and the total paid. |
| BookingResult.java | Returns SUCCESS, INVALID_REQUEST, SOLD_OUT or PAYMENT_FAILED. |
| BookingManager.java | Coordinates the booking flow and validates before any service calls. |
| IEventRepository.java | Checks availability and saves a paid booking. |
| IPaymentGateway.java | Accepts the total in cents and returns a transaction ID. |
| INotificationService.java | Sends confirmation for a paid booking. |
| PaymentFailedException.java | Signals an unsuccessful payment from the gateway. |

The test file is `src/test/java/edu/course/booking/BookingManagerTest.java`. The starter example tests remain unchanged. Mockito's proxy mock maker is configured in `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`.

## 2. How to run

Open the project folder (the one containing `pom.xml`) in IntelliJ IDEA or VS Code. Use a JDK version 17 or higher and Maven 3.9 or higher.

```bash
java -version
mvn -version
mvn clean test
```

To execute only the booking tests:

```bash
mvn -Dtest=BookingManagerTest test
```

Inspect `target/surefire-reports/` for the JUnit results and `target/site/jacoco/index.html` for the optional coverage report generated during the test phase.

## 3. How BookingManager works

1. Reject invalid input and return INVALID_REQUEST before touching any dependency.
2. Calculate the total in cents (quantity × price).
3. Call the event repository with the exact event ID. If sold out, return SOLD_OUT immediately.
4. Process payment once with the calculated amount.
5. Catch PaymentFailedException, or reject a missing transaction ID, and return PAYMENT_FAILED.
6. Create a Booking, then call saveBooking and sendConfirmation, in that order.
7. Return SUCCESS containing the actual transaction ID.

The constructor receives all three dependency interfaces, allowing test doubles to replace real external services. No real money, database, network request or notification is involved.

## 4. How the tests work

JUnit uses annotations to mark test methods and parameterized tests. Mockito creates fake versions of the three interfaces and allows a test to control their responses and verify their calls.

- `@ExtendWith(MockitoExtension.class)`: integrates Mockito with JUnit 5 and initializes annotated mocks.
- `@Mock`: creates a mock dependency.
- `@BeforeEach`: constructs a new BookingManager for every test execution.
- `when(...).thenReturn(...)`: stubs a controlled response, such as a successful transaction ID.
- `thenThrow(...)`: simulates a failed payment without any real gateway.
- `@ParameterizedTest` / `@MethodSource`: runs the same test body separately for each row of test data.
- `assertEquals`: checks actual and expected result or amount.
- `ArgumentCaptor<Booking>`: captures the saved Booking so its fields can be checked.
- `InOrder`: checks the sequence of dependency calls.
- `verify(..., never())`: verifies a prohibited interaction never occurred.
- `verifyNoInteractions`: ensures no service methods were invoked.
- `verifyNoMoreInteractions`: rejects unverified extra calls.

### Arrange / Act / Assert example

```java
when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(true); // Arrange
BookingResult result = manager.book(validRequest());       // Act
assertEquals(BookingResult.Status.SOLD_OUT, result.getStatus()); // Assert
verify(eventRepository).isSoldOut(EVENT_ID);
verifyNoInteractions(paymentGateway, notificationService);
```

## 5. Traceability and execution

| Requirement | Test method | Required executions | Expected interaction count (availability/payment/save/confirm) |
|---|---|---:|---|
| M1-US1 / TC-M1-01a–d | successfulBookingChargesSavesAndNotifiesInOrder | 4 | 1 / 1 / 1 / 1 |
| M1-US2 / TC-M1-02a–k | invalidRequestStopsBeforeAnyDependency | 11 | 0 / 0 / 0 / 0 |
| M1-US3 / TC-M1-03 | soldOutEventStopsBeforePayment | 1 | 1 / 0 / 0 / 0 |
| M1-US4 / TC-M1-04 | failedPaymentStopsBeforeSavingAndConfirmation | 1 | 1 / 1 / 0 / 0 |

The five supplemental tests cover a null request object, one amount overflow case, and three missing transaction ID cases (null, empty, whitespace-only). The total is 22 booking executions plus the four unchanged example executions.

Final clean build (Java 17.0.21.1, Maven 3.9.11; command `mvn clean test`): **BUILD SUCCESS — 26 tests run, 0 failures, 0 errors, 0 skipped.** JaCoCo measured 31/31 lines and 26/26 branches covered in BookingManager (100% for each). Coverage is supporting evidence, not proof of complete correctness.

### Assumptions and review points

- The existing `IPaymentGateway.processPayment(int)` API and Booking's int total were preserved. For an otherwise positive price whose multiplied total exceeds Integer.MAX_VALUE, the implementation returns INVALID_REQUEST before using any dependency. The instructor's specification does not define overflow policy; the team should confirm this defensive choice or jointly migrate the amount API to long. All 17 required scenarios are within range.
- The return type now expresses invalid requests and failed payments as statuses, following the team's report and test cases. The checked PaymentFailedException remains part of the gateway interface; BookingManager catches it internally.
- A null/empty/whitespace transaction ID is treated as payment failure, consistent with the gateway's documented nonblank success contract.
- Mockito's proxy mock maker supports interface mocks without runtime bytecode attachment. This resolves an environment-specific failure of the default inline mock maker; class mocking is not required in M1.

## 6. Actual local TDD evidence

These are genuine local AI-assisted development commits created as the tests were executed, not reconstructed commits or proof of individual student contribution. The included verification logs contain the executed Maven output. The team must review and independently verify the work before using these references in its report.

| Behavior | Red | Green | Refactor |
|---|---|---|---|
| Invalid request | `d648f12` — 13 errors because the manager threw IllegalArgumentException | `06ac0f1` — 22 total executions passed after converting invalid input to a result before service calls | `dc65f79` — replaced exception-driven validation with a clear boolean guard; 22 passed |
| Payment failure | `bc334ce` — 4 errors because PaymentFailedException escaped | `51d4942` — caught payment exceptions and returned the failure status; 26 passed | `f17ddf5` — returned failure directly for missing transaction ID and removed unnecessary checked-exception declarations from unrelated tests; 26 passed |

The success and sold-out cases were verified first against the real existing implementation (commit `12a4d5c`), rather than inventing failing tests.

## 7. Mocking limitation

A broad payment stub such as `when(gateway.processPayment(anyInt())).thenReturn("txn-001")` might allow an incorrect charge to succeed. This suite uses explicitly calculated expected totals as independent test data, stubs the exact amount, checks it through Mockito verification, and verifies the persisted booking's amount. This reduces the risk of a false positive. Mocks still cannot prove a real payment provider, repository, or notification system behaves correctly.

## 8. AI use log (draft for team review)

- Date: 2026-11-28.
- Tool: ChatGPT.
- Purpose: inspect the existing repository and requirements, write JUnit/Mockito tests based on the teammate's 17 documented cases, resolve two production/test-contract mismatches, run tests and document the actual local TDD progression.
- Files: BookingManagerTest.java, BookingManager.java, BookingResult.java, Mockito test-resource configuration, README and this implementation note.
- Verification performed by assistant: actual Java 17/Maven 3.9.11 execution and red/green/refactor runs, with final clean build.
- Team verification and decision: **pending independent student review and execution**. Do not claim student review, participation, or submission that has not happened.

## 9. Next step for the team

Review the test cases and source together, independently run the build, confirm the overflow policy, and make meaningful reviewed contributions through each student's own GitHub account. The local branch and bundle are review material, not the final Moodle package. No remote writes were made.
