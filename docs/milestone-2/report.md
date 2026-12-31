# Ticket Booking System

Software Testing (2010031410) · Milestone 2 · Cumulative report

31 December 2026

| Team member | Student ID |
|---|---|
| Ahmad Hisham Abdullah | 2145341 |
| Obadah Taha Al-Zuyood | 2338998 |
| Faisal Mo'tasem Khasawneh | 2146703 |
| Qusai Mohammed Ashour | 2332531 |

https://github.com/quasi-ashour/testing-

## 01 / Booking workflow

Our first question was whether a customer could book tickets without being charged for a sold-out event. In Milestone 2 we added another check. When a discount applies, does the amount on the saved booking match what the customer actually paid?

### What we tested

The customer supplies a customer ID, event ID, ticket quantity and price per ticket in cents. A valid request has two nonblank IDs, one to five tickets and a positive price. We reject a missing request or a subtotal too large for the gateway's integer amount before calling any service.

| Situation | Result | What we expect the services to do |
|---|---|---|
| Valid payment | SUCCESS | Check availability, charge once, save the paid booking and send one confirmation, in that order. |
| Invalid details | INVALID_REQUEST | Stop before any external call. |
| Sold-out event | SOLD_OUT | Check availability once. Do not charge, save or notify. |
| Declined payment or missing transaction ID | PAYMENT_FAILED | Stop after the payment attempt. Do not save or notify. |

### Why we pass the services into the constructor

BookingManager takes an IEventRepository, an IPaymentGateway and an INotificationService. In the tests we can make the repository report that an event is sold out without setting up an event or connecting to a database. We then check both the result and the absence of a payment call.

The same approach lets us simulate a declined payment or an empty transaction ID. We use the real DiscountCalculator because its rules run locally and the result is part of the behavior we want to check.

> A success requires a nonblank transaction ID. Only then does BookingManager save the booking and pass that same object to the notification service.

## 02 / Two test-driven changes

The success and sold-out tests passed at 12a4d5c. The two cycles below are AI-authored development records. The counts come from the original implementation notes at 0b59c58.

### Cycle 1   Invalid requests

| Stage | Commit | What happened |
|---|---|---|
| Red | d648f12 | Thirteen cases ended in errors. Invalid input raised an exception instead of returning INVALID_REQUEST. |
| Green | 06ac0f1 | Converting invalid input into a result stopped the request before any service call. All 22 executions passed. |
| Refactor | dc65f79 | A boolean guard simplified validation. The same 22 executions passed. |

### Cycle 2   Failed payments

| Stage | Commit | What happened |
|---|---|---|
| Red | bc334ce | Four cases ended in errors. The manager let payment exceptions escape to the caller. |
| Green | 51d4942 | The manager caught PaymentFailedException and returned PAYMENT_FAILED. All 26 executions passed. |
| Refactor | f17ddf5 | Missing IDs now return failure directly. We also removed unnecessary exception declarations. All 26 passed. |

### How to read the evidence

A student later replayed both cycles and reported 22 booking tests and four starter examples passing. Appendix B separates that replay from the nine AI-authored commits and identifies the team’s own work.

> After adding discounts, we kept the original failure checks. If payment fails, the manager must neither save the booking nor send a confirmation.

## 03 / From a percentage to a payment

A regular customer orders two tickets at 2,500 cents each. They subscribe to the newsletter and placed ten orders in the past year. The base rate is 5%, their customer type adds 3%, the newsletter adds 2% and loyalty adds 5%.

| Step | Calculation | Result |
|---|---|---|
| Subtotal | 2 × 2,500 | 5,000 cents |
| Discount | 5,000 × 15 ÷ 100 | 750 cents |
| Payment | 5,000 − 750 | 4,250 cents |

### Where a single cent matters

Section 7.1 requires integer division on the discount. We multiply using a long to avoid overflow, discard any fraction of a cent and subtract the whole discount from the subtotal. At 7%, a 505-cent booking earns 35.35 cents off. Only 35 cents are deducted, so the gateway receives 470 cents.

The original four-argument request assumes a new customer with no previous orders and no newsletter subscription. At the 5% base rate an 11-cent ticket earns just 0.55 cents off, so it still costs 11 cents. At 20 cents the first whole cent comes off. Rounding the final price would get the 11-cent case wrong.

### What the Mockito check catches

A stub that accepts any amount could return a transaction ID even for a charge of 5,000 cents. Our test supplies the expected 4,250 cents directly, verifies the gateway call and captures the saved booking to check the amount. It also verifies that the same booking goes to the notification service.

> This checks our side of the payment contract. A mock cannot tell us whether a real provider would accept the request or deliver a confirmation.

## 04 / Input space partitioning

We grouped inputs by the rules that change the discount. Every possible value of each Java parameter belongs to exactly one block for that parameter. We check combinations of blocks separately because a valid value can still be impossible for a particular customer.

| Characteristic | Blocks | Reason for the split |
|---|---|---|
| A · Customer type | A1 NEW, A2 REGULAR, A3 PREMIUM, A4 null | The three enum values add 0%, 3% or 5%. A missing type is invalid. |
| B · Orders last year | B1 below 0, B2 from 0 to 9, B3 at least 10 | Negative counts are invalid. Loyalty starts at 10 and adds 5%. |
| C · Newsletter | C1 true, C2 false | A subscriber receives 2% extra. A boolean has no third value. |

### The constraint on new customers

A NEW customer with 10 or more orders is infeasible under the project rules. Newsletter membership cannot change that. We exclude both NEW / 10+ / false and NEW / 10+ / true from valid cases and test that the calculator rejects each one.

A null type or a negative order count is invalid on its own. The calculator throws IllegalArgumentException. The booking manager translates this into INVALID_REQUEST before it checks availability.

### How we worked out the expected percentages

Every valid profile starts at 5%. We add the customer, newsletter and loyalty bonuses, then cap the result at 15%. For a PREMIUM subscriber with 11 orders, the raw sum is 5 + 5 + 2 + 5 = 17. The expected result is 15%.

> Three valid types × two valid order blocks × two subscription states give 12 block combinations. Removing the two infeasible combinations leaves 10.

## 05 / Covering every feasible pair

We used one JUnit 5 parameterized test, coversFeasiblePairs, with six CsvSource rows. The expected values are constants worked out from the rules. Each row runs independently and its display name identifies the corresponding PW case.

| ID | Type | Orders | Newsletter | Discount |
|---|---|---|---|---|
| PW01 | NEW | 0 | No | 5% |
| PW02 | NEW | 5 | Yes | 7% |
| PW03 | REGULAR | 9 | Yes | 10% |
| PW04 | REGULAR | 10 | No | 13% |
| PW05 | PREMIUM | 5 | No | 10% |
| PW06 | PREMIUM | 10 | Yes | 15% |

### How we checked coverage

| Pair of inputs | Covered | Where to find each pair |
|---|---|---|
| Type × orders | 5 of 5 | NEW below 10 appears in PW01 and PW02. PW03–PW06 cover both order blocks for REGULAR and PREMIUM. |
| Type × newsletter | 6 of 6 | Each type appears once with and once without a subscription. |
| Orders × newsletter | 4 of 4 | PW01 and PW02 cover both states below 10. PW04 and PW06 cover both at 10 or more. |

> All 15 feasible pairs appear. Every row is needed because removing any one loses a unique type and newsletter pair.

### What the six rows can miss

A defect that only affects PREMIUM subscribers below ten orders could pass all six rows. PW05 has the right order block but no subscription. PW06 has a subscription but reaches the loyalty threshold. Covering each pair does not guarantee that all three conditions occur together.

## 06 / Boundary checks and test results

The eight focused tests exercise invalid inputs, the 15% cap and the change from nine to ten orders. F01–F04 check the exception message as well as the exception type, so a change to the wording alone can fail a test.

| ID | Input | Expected behavior |
|---|---|---|
| F01 | REGULAR, −1 order, no newsletter | Reject a negative order count. |
| F02 | Missing type, 0 orders, no newsletter | Reject the missing customer type. |
| F03 | NEW, 10 orders, no newsletter | Reject the infeasible combination. |
| F04 | NEW, 10 orders, subscribed | Reject it even with a subscription. |
| F05 | REGULAR, 10 orders, subscribed | Reach exactly 15%. |
| F06 | PREMIUM, 11 orders, subscribed | Cap the raw 17% at 15%. |
| F07 | NEW, 9 orders, both newsletter states | Return 5% without and 7% with the newsletter. |
| F08 | PREMIUM, no newsletter, 9 then 10 orders | Move from 10% to 15% at the loyalty threshold. |

F07 and F08 each make two calls in a single test. The focused CSV therefore contains ten input rows for eight JUnit executions.

### Command-line results

Codex ran mvn clean test with Java 17 and Maven 3.9.9 on a restored copy of ed02944. The submission manifest identifies the final packaged revision.

| Test class | Passed | Scope |
|---|---|---|
| BookingManagerTest | 33 | Booking workflow and payment amount |
| DiscountCalculatorTest | 14 | Six pair-wise and eight focused tests |
| EvenNumberCheckerTest | 4 | Original starter examples |

> 51 executions passed. There were no failures, errors or skipped tests.

## 07 / Team contributions

Each of us describes our contribution below. Appendix A explains where we used AI. Appendix B accounts for the nine Milestone 1 commits that Git attributes to ChatGPT.

### Ahmad Hisham Abdullah

I wrote down what makes a booking valid, what the customer should see in each scenario and which services the tests need to replace. (`3db0677`, `ca22471`)

My part was keeping older requests working and checking the amount sent to payment. I used Codex to restore the original constructor and add tests. One checks that a 5,000-cent booking with 15% off sends 4,250 cents to the gateway and saves that same amount. (`4643f4e`)

### Obadah Taha Al-Zuyood

I wrote the booking cases, including the smallest and largest ticket quantities and the calls we expect when a booking fails. (`4b7f98c`)

I supplied the calculator, customer types and initial tests in a ZIP. The calculator returns a percentage, so the booking code only needs to work out the charge. The two Java classes in my ZIP match the ones Faisal integrated. (`b816de9`)

### Faisal Mo'tasem Khasawneh

I built the booking classes and interfaces (`7511f41`) and merged the TDD branch (`33574fc`). My separate JUnit revision (`3300547`) is on the implementation branch.

I split the inputs into blocks, ruled out the impossible combinations and chose six rows that cover all 15 feasible pairs. I automated those rows, connected the calculator to booking and checked that a 505-cent booking costs 470 cents after the discount. (`e76d1b5`)

### Qusai Ashour

I added the first report and documented the Git transfer, the reported test replay and our use of AI. (`581b584`, `fe243c5`, `0113727`)

**Automated Testing (DiscountCalculatorTest)** — I verified the JUnit 5 parameterized pair-wise automation (PW01–PW06), added boundary value tests (F07–F08) and exception-message assertions (F01–F04), removed the extra archive and verified command-line `mvn test` execution. (`ed02944`)

## A / AI use declaration and log

We used ChatGPT and Codex for code, tests, Git tasks and report drafts. In Milestone 1, Git lists ChatGPT as the author of nine commits. Appendix B accounts for all nine. In Milestone 2, some work submitted under a team member’s account also involved Codex. We describe that assistance here.

| Date and tool | Work assisted | What we kept or changed |
|---|---|---|
| November 2026 · ChatGPT | Helped organize requirements, merged the starting code, wrote booking tests, changed validation and payment handling, and documented the results. | We kept the original commit history. The two TDD cycles and their recorded results appear in Section 02. |
| November 28 · ChatGPT | Suggested Git commands and helped resolve a folder path error when transferring the TDD branch. | The transfer preserved the original authors. Faisal merged the branch in pull request #2 (33574fc). |
| December 26–27 · Codex | Drafted an integration using Obadah’s archive. The first draft rounded the final charge instead of dropping fractional cents from the discount. | At 5% off, 11 cents must still cost 11 cents. The draft was corrected. We kept the calculation already in Faisal’s e76d1b5. |
| December 28 · Codex | Restored the four-argument constructor, wrote additional booking tests, helped combine overlapping work and drafted the integration notes. | Ahmad’s 4643f4e includes these changes. The automated run passed 49 tests, including the 4,250-cent payment and the 11-cent case. |
| December 31 · Codex | Compared the CSV cases with the tests, checked the 15 feasible pairs and drafted the report, AI log, contribution statements and submission instructions. | Codex ran 51 tests on ed02944 and checked the commit history against the team’s records when revising this report. |

### What the test runs establish

Qusai reported running `mvn test` when checking the calculator tests. The 51-test result in Section 06 comes from a separate Codex-run build. Passing tests show what the code did for those inputs. They cannot establish who designed or independently reviewed a test.

## B / Who did what in Milestone 1

Our first report left a gap between the Git history and our contribution table. Git records nine commits under “ChatGPT (AI-assisted local development)”. Six form the two TDD cycles. The other three cover the merge, baseline tests and documentation. We count none of the nine as a student-authored commit.

| Commit | Role | What changed |
|---|---|---|
| 5941572 | Merge | Brought together Obadah’s written cases (4b7f98c) and Faisal’s booking implementation (7511f41). |
| 12a4d5c | Baseline | Added Mockito setup and automated the success and sold-out scenarios. Both already passed. |
| d648f12 | Invalid request · Red | Added invalid-request tests and the result state they expected. Thirteen cases ended in errors. |
| 06ac0f1 | Green | Returned INVALID_REQUEST before calling any service. |
| dc65f79 | Refactor | Replaced exception-based validation with a boolean check. |
| bc334ce | Payment · Red | Added failure cases and the payment-failure result. Four cases ended in errors. |
| 51d4942 | Green | Caught payment exceptions and returned PAYMENT_FAILED. |
| f17ddf5 | Refactor | Handled missing transaction IDs directly and simplified test method declarations. |
| 0b59c58 | Documentation | Updated the README and recorded results and design decisions in the implementation notes. |

### How the team’s work relates to those commits

Ahmad documented the expected behavior (3db0677). Obadah wrote the cases and Faisal supplied the starting code. The AI-authored tests turned those cases into executable checks. Faisal later merged the history (33574fc). Qusai added the report and the replay record (581b584, 0113727).

### What a student replayed

The log in 0113727 records a student replaying both cycles in Eclipse, restoring the final branch and reporting 26 passing tests. It does not name the student or give separate test output for each replayed stage. We can document the replay, but cannot attribute the original TDD steps to any team member.
