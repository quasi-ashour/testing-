# Software Testing Semester Project — Ticket Booking System

Milestone 1 implements and tests the booking workflow using Java 17, JUnit 5, Mockito and Maven. The `BookingManager` validates a request, checks availability, processes payment, saves the paid booking and sends confirmation. All external dependencies are represented by interfaces and mocked in the unit tests.

Implementation and review guide: [Milestone 1 implementation notes](docs/milestone-1-implementation-notes.md).
Test design: [Milestone 1 test cases](docs/milestone-1-test-cases.md).

In Milestone 2, `BookingManager` applies the customer's discount before asking for payment.
The [booking examples](docs/milestone-2-integration-notes.md) explain how the charge is calculated.
The [ISP and pair-wise test design](docs/milestone-2/ISP-and-Pairwise.md) covers the discount rules.
The [cumulative report](docs/milestone-2/report.pdf) includes the team contributions and AI use log.
An [editable version](docs/milestone-2/report.md) is also available.

## Quick start

### Requirements

- Java 17 or later
- Maven 3.9 or later
- Git

Check your installation:

```bash
java -version
mvn -version
git --version
```

Run all tests (including the four original example test executions):

```bash
mvn clean test
```

Run only the booking tests:

```bash
mvn -Dtest=BookingManagerTest test
```

The test suite uses Mockito's interface-only proxy mock maker, configured in `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`. This avoids relying on dynamic JVM attachment. It is appropriate here because all three dependencies are interfaces; revisit it if a later milestone requires mocking concrete classes.

Generate the optional JaCoCo report:

```bash
mvn clean test jacoco:report
```

The HTML report will be available at `target/site/jacoco/index.html`.

## Where to work

- Production code: `src/main/java/edu/course/booking/`
- Test code: `src/test/java/edu/course/booking/`
- Report and submission templates: `docs/templates/`
- Student guides: `docs/guides/`

You may add small supporting classes and packages when needed. Do not add a GUI, database, REST API, or real external integrations.

## Suggested workflow

1. Read `PROJECT_SPECIFICATION.md`.
2. Add all team members to the repository.
3. Complete `docs/templates/TEAM_CONTRIBUTION_MATRIX.md` as work progresses.
4. For TDD work, commit the failing test, the minimum implementation, and any meaningful refactoring.
5. Run `mvn clean test` before pushing.
6. Complete the report, manifest, AI declaration/log, and checklist.
7. Create the Moodle submission using the script in `scripts/` or the equivalent commands in the submission guide.

## Important

- Do not commit passwords, tokens, private data, or build output.
- All group members must make meaningful commits from their own accounts.
- AI-assisted work must be reviewed, verified, and disclosed as required by the specification.
- The submitted commit hash must match the assessed repository state.
