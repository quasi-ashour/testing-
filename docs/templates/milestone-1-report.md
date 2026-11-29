# Milestone 1 report supplement

See the [Milestone 1 report](report.pdf) for the booking design, requirements, TDD commits and discussion of mocking.

- Group number:
- Revision reviewed: `18aba812b6e2b830f738be37f862ae3e12da92e6`
- Final submission commit:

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
