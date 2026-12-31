# Milestone 2 — Input Space Partitioning and Constrained Pair-wise Testing

**Project:** Ticket Booking System


**Milestone:** 2


**Testing technique:** Input Space Partitioning (ISP) and Constrained Pair-wise Testing

## 1. Introduction
This document presents the input space partitioning model and constrained pair-wise test design for the Discount Calculator.
The objective is to divide the input domain into valid and invalid equivalence classes, identify constraints between input characteristics, and select a small set of test cases that achieves complete feasible pair-wise coverage.

## 2. Input Characteristics and Partitions
Three input characteristics are considered.

### Characteristic A — Customer Type

| Block | Input | Classification |
|---|---|---|
| A1 | NEW | Valid |
| A2 | REGULAR | Valid |
| A3 | PREMIUM | Valid |
| A4 | null | Invalid |

### Characteristic B — Annual Order Count

| Block | Input | Classification |
|---|---|---|
| B1 | Orders less than 0 | Invalid |
| B2 | 0–9 orders | Valid |
| B3 | 10 or more orders | Valid, subject to constraints |

### Characteristic C — Newsletter Subscription

| Block | Input | Classification |
|---|---|---|
| C1 | true | Valid |
| C2 | false | Valid |

These partitions correspond to the calculator's Java input types: CustomerType, int, and boolean.

## 3. Constraints

The following constraints apply:

1. Customer type cannot be null.
2. Annual order count cannot be negative.
3. A NEW customer cannot have 10 or more orders in the last year.
4. REGULAR and PREMIUM customers may have 10 or more orders.
5. Newsletter subscription does not change the validity of the customer type and order-count combination.

The following combinations are infeasible:
- NEW + 10 or more orders + newsletter subscribed.
- NEW + 10 or more orders + newsletter not subscribed.

Invalid inputs and infeasible combinations are tested separately from the valid pair-wise suite.

## 4. Discount Calculation Rules
The calculator follows these rules:
- Base discount: 5%.
- Newsletter bonus: 2%.
- NEW customer bonus: 0%.
- REGULAR customer bonus: 3%.
- PREMIUM customer bonus: 5%.
- Loyalty bonus: 5% for 10 or more orders.
- Maximum discount: 15%.
The final discount is calculated as:

Final Discount = Minimum (Raw Discount, 15%)

## 5. Constrained Pair-wise Test Design
The valid input model initially contains:
3 customer types × 2 order-count blocks × 2 newsletter states = 12 combinations.
Two combinations are infeasible because NEW customers cannot have 10 or more orders.

Therefore:
12 − 2 = 10 feasible combinations.

The following six test cases were selected to achieve complete feasible pair-wise coverage.

| ID | Customer Type | Orders | Newsletter | Expected |
|---|---|---:|---|---:|
| PW01 | NEW | 0 | false | 5% |
| PW02 | NEW | 5 | true | 7% |
| PW03 | REGULAR | 9 | true | 10% |
| PW04 | REGULAR | 10 | false | 13% |
| PW05 | PREMIUM | 5 | false | 10% |
| PW06 | PREMIUM | 10 | true | 15% |

## 6. Pair-wise Coverage Analysis
The selected cases cover all feasible pairs between the three characteristics.

### A × B — Customer Type and Order Count

| Feasible Pair | Covering Test |
|---|---|
| NEW + 0–9 | PW01, PW02 |
| REGULAR + 0–9 | PW03 |
| REGULAR + 10+ | PW04 |
| PREMIUM + 0–9 | PW05 |
| PREMIUM + 10+ | PW06 |

### A × C — Customer Type and Newsletter

| Feasible Pair | Covering Test |
|---|---|
| NEW + false | PW01 |
| NEW + true | PW02 |
| REGULAR + false | PW04 |
| REGULAR + true | PW03 |
| PREMIUM + false | PW05 |
| PREMIUM + true | PW06 |

### B × C — Order Count and Newsletter

| Feasible Pair | Covering Test |
|---|---|
| 0–9 + false | PW01, PW05 |
| 0–9 + true | PW02, PW03 |
| 10+ + false | PW04 |
| 10+ + true | PW06 |

Total feasible pairs:
- A × B: 5
- A × C: 6
- B × C: 4
Total: 15 feasible pairs.

Coverage = 15 / 15 × 100 = 100%.

The six-row suite is minimal because each row covers a unique A × C pair, and all six feasible A × C pairs must be covered.

Compared with exhaustive testing of all 10 feasible combinations, the selected suite uses 6 tests, a 40% reduction.

## 7. Additional Focused Test Cases
Pair-wise testing is complemented by focused tests for invalid inputs, constraints, and discount boundaries.

| ID | Customer Type | Orders | Newsletter | Expected Result |
|---|---|---:|---|---|
| F01 | REGULAR | -1 | false | IllegalArgumentException |
| F02 | null | 0 | false | IllegalArgumentException |
| F03 | NEW | 10 | false | IllegalArgumentException |
| F04 | NEW | 10 | true | IllegalArgumentException |
| F05 | REGULAR | 10 | true | 15% |
| F06 | PREMIUM | 11 | true | 15% |
| F07 | NEW | 9 | false / true | 5% / 7% |
| F08 | PREMIUM | 9 / 10 | false | 10% / 15% |

F01–F04 check both the exception type and the exact validation message. F07 holds the order count at nine and changes only the subscription. F08 holds the subscription at false and changes only the order count. Each of these last two tests makes two calls, recorded on separate lines in [focused-cases.csv](focused-cases.csv).

These tests complement the six pair-wise cases and provide additional boundary and invalid-input coverage.

## 8. Limitations

Pair-wise coverage verifies interactions between every feasible pair of input blocks.

It does not guarantee:
- Coverage of every feasible three-way combination.
- Coverage of every possible integer order count.
- Complete statement or branch coverage.
- Correctness of unrelated application components.

For example, the six rows include PREMIUM with 0–9 orders and PREMIUM with a newsletter subscription, but never both together. A bug that only affects PREMIUM subscribers below ten orders could still pass these tests.

## 9. Conclusion
The ISP model identifies the valid and invalid input partitions and defines the constraints between customer type and annual order count.

The six selected pair-wise test cases cover all 15 feasible pairs, achieving 100% feasible pair-wise coverage.

Eight additional focused tests address invalid inputs, infeasible combinations, and discount boundaries.

Together, these cases provide systematic and efficient testing of the Discount Calculator input space.
