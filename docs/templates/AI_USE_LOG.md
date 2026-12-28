# AI Use Log

Complete this log only for material AI assistance that influenced assessed code, tests, test data, models, or report analysis. Minor autocomplete, formatting, and grammar corrections do not require separate entries.

| Date | Tool | Purpose and prompt summary | Files or sections affected | How the output was checked | Decision |
|---|---|---|---|---|---|
| November 28, 2026 | ChatGPT | Assisted with Git command-line (`cmd`) commands for uploading the TDD (Red-Green-Refactor) commits, and helped troubleshoot and correct file path issues during the upload process. | Git repository history (`m1-tdd-evidence` branch) and project file paths | Executed the suggested commands in Command Prompt, verified the corrected file paths with `git status` and `git log --oneline`, and confirmed all commits pushed cleanly to GitHub. | Accepted |

### Milestone 2 booking review

| Date | Tool | Task | Files | Checks | Decision |
|---|---|---|---|---|---|
| December 26–27, 2026 | Codex | Tried the calculator with the booking workflow and checked how to handle fractions of a cent. | BookingManager, BookingRequest and BookingManagerTest | The first draft rounded the charge. Section 7.1 requires dropping fractional cents from the discount. The corrected draft passed 48 tests on Java 17. | Kept the team's implementation from e76d1b5, which already follows this rule. |
| December 28, 2026 | Codex | Restored the original request constructor, added payment and validation tests, and explained the examples. | BookingRequest, BookingManagerTest, README and integration notes | All 49 tests passed on Java 17, including the 4,250-cent charge and the 11-cent ticket. | Awaiting student review. |
| December 28, 2026 | Codex | Drafted the booking section of the report and updated the contribution matrix. | Booking integration report and team matrix | Compared the descriptions with the source, test results, commit history and Milestone 1 contribution table. | Student review and team confirmation pending. |

## Student responsibility

For every retained output, confirm that the team:

- checked it against the project requirements;
- executed and reviewed affected tests;
- verified expected results independently; and
- can explain and modify the submitted work.
