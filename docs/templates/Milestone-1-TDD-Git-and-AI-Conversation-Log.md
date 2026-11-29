# Milestone 1 — TDD Git Upload and AI-Assistance Conversation Log

**Repository:** https://github.com/quasi-ashour/testing-  
**Destination branch:** [m1-tdd-evidence](https://github.com/quasi-ashour/testing-/tree/m1-tdd-evidence)  

This log records the user's terminal screenshots and the related ChatGPT conversation. It distinguishes the previously executed, AI-assisted development commits from the student's subsequent independent replay and Git upload. It is a record of the activity, not a claim that the student personally authored the earlier AI-assisted commits.

## 1. Verification before uploading

The student imported the modified Maven project into Eclipse, replayed both recorded Red–Green–Refactor cycles, restored the final branch, and ran a clean Maven test build.

The user reported this final result:

> **Tests run: 26, Failures: 0, Errors: 0, Skipped: 0**

There were 22 ticket-booking test executions plus four unchanged starter-example test executions. The two original TDD cycles covered invalid booking requests and payment failures.

## 2. Git command log

Because the student used a separately extracted Eclipse project, the verified project and its Git history had to be transferred to the original repository. A Git fetch and fast-forward merge were used instead of manually copying source files or creating replacement commits.

### Step 1 — Select the destination branch

**Original repository folder:**

    C:\Users\Faisal\Documents\GitHub\testing-1

Command:

    git switch m1-tdd-evidence

The user reported:

    Already on 'm1-tdd-evidence'

The source project used the branch `m1-junit-tests` locally. The destination was `m1-tdd-evidence`.

### Step 2 — Initial fetch attempt

Command:

    git fetch "C:\Users\Faisal\Downloads\Ticket-Booking-M1-Eclipse" m1-junit-tests

Observed error:

    fatal: 'C:\Users\Faisal\Downloads\Ticket-Booking-M1-Eclipse' does not appear to be a git repository
    fatal: Could not read from remote repository.

The extracted ZIP contained a second folder with the same name. The first command targeted the outer directory instead of the actual Git repository.

### Step 3 — Fetch from the correct source directory

Corrected command:

    git fetch "C:\Users\Faisal\Downloads\Ticket-Booking-M1-Eclipse\Ticket-Booking-M1-Eclipse" m1-junit-tests

The terminal screenshot showed a successful fetch, including:

    * branch            m1-junit-tests -> FETCH_HEAD

### Step 4 — Transfer the commits by fast-forward merge

Command:

    git merge --ff-only FETCH_HEAD

Observed output (excerpt):

    Updating 9bdf376..0b59c58
    Fast-forward
    12 files changed, 650 insertions(+), 3 deletions(-)

The merge brought over the booking implementation, the JUnit/Mockito tests, and the documentation, along with the existing historical commits. The fast-forward operation moved the destination branch pointer to the existing source commit; it did not create a new merge commit or rewrite the original commits.

### Step 5 — Confirm the commit history

Command:

    git log --oneline -8

Output transcribed from the user's screenshot:

    0b59c58 (HEAD -> m1-tdd-evidence) docs: explain milestone one tests, evidence, and review assumptions
    f17ddf5 refactor: return payment failure directly for missing transaction IDs
    51d4942 fix: convert gateway payment failure to a booking result
    bc334ce test: expose payment-failure result contract mismatch
    dc65f79 refactor: validate booking fields with a boolean guard
    06ac0f1 fix: return invalid request before using dependencies
    d648f12 test: expose invalid-request result contract mismatch
    12a4d5c test: verify successful and sold-out bookings

| TDD phase | Invalid request | Failed payment |
|---|---|---|
| Red | d648f12 | bc334ce |
| Green | 06ac0f1 | 51d4942 |
| Refactor | dc65f79 | f17ddf5 |

Command:

    git branch --show-current

Observed response:

    m1-tdd-evidence

### Step 6 — Push to GitHub

Command:

    git push -u origin m1-tdd-evidence

The student completed GitHub authentication in the browser. The terminal screenshot showed:

    To https://github.com/quasi-ashour/testing-.git
     * [new branch]      m1-tdd-evidence -> m1-tdd-evidence
    branch 'm1-tdd-evidence' set up to track 'origin/m1-tdd-evidence'.

This confirmed the branch was published successfully. The push targeted `m1-tdd-evidence`, not `main`. No new TDD commits were created during this transfer, and the original commit IDs and author metadata were retained.

## 3. Conversation about the AI-assisted author shown on GitHub


### Exchange  — Whether AI-assisted authorship is permitted

The user's question below refers to the AI-assisted label on the GitHub history. The original local development commit author metadata was recorded as **ChatGPT (AI-assisted local development)**. The exact user wording was:

**User (verbatim):**

> it says that it is ai assisted 
> 
> looking at the folder with the project requirements 
> 
> it shouldn't be an issue right?

**ChatGPT (verbatim):**

> Yes, **AI assistance is explicitly permitted** according to Section 4 (*Responsible Use of Generative AI*) in your `Software_Testing_Project.pdf`.
>
> However, there are important conditions.
>
> | Project requirement | Your current status |
> |---|---|
> | Using AI to assist with code and test implementation | Permitted |
> | Declaring material AI assistance | Required |
> | Independently executing and verifying tests | Completed |
> | Understanding and explaining the code | Required |
> | Preserving genuine TDD history | Preserved |
> | Making meaningful individual GitHub commits | Still required |
>
> The fact that the commits are labelled **AI-assisted** is not itself a violation. Transparency is preferable to concealing AI involvement.
>
> However, the existing AI-authored commits and your independent TDD replays do not automatically satisfy the individual contribution requirement. You should document your verification and make a meaningful contribution under your own GitHub account.
>
> Also, your group must include the assistance in the **AI Use Log** and **AI Use Declaration**.
>
> **My conclusion:** The AI-assisted label isn't the problem. What matters is how the assistance was used, whether you understand the implementation, and whether your individual contribution is accurately documented. I cannot guarantee your instructor's acceptance, but disclosing the assistance is the correct approach.

## 4. Final status and remaining responsibilities

- The student successfully fetched and fast-forwarded the existing commits into the original repository and pushed the destination branch using their own authenticated GitHub access.
- The project requirements allow supporting AI use with disclosure and independent verification, but do not allow fabricated evidence or AI to replace the group's analysis and decision-making. The student must understand, review, and make a meaningful individual contribution; uploading existing AI-authored commits alone does not automatically satisfy that requirement.
- The team must record actual verification, TDD references, contributions, and the material AI assistance in the Milestone 1 report and submission declaration.



