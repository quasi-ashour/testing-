# AI use declaration and log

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

## Appendix B — Who did what in Milestone 1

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

[Student replay and Git transfer record](Milestone-1-TDD-Git-and-AI-Conversation-Log.md) · [Development run notes](../milestone-1-implementation-notes.md) · [Team contribution matrix](TEAM_CONTRIBUTION_MATRIX.md)
