# Team contribution matrix

| Team member | Milestone 1 | Milestone 2 |
|---|---|---|
| Ahmad Hisham Abdullah | I wrote down what makes a booking valid, what the customer should see in each scenario and which services the tests need to replace. (`3db0677`, `ca22471`) | My part was keeping older requests working and checking the amount sent to payment. I used Codex to restore the original constructor and add tests. One checks that a 5,000-cent booking with 15% off sends 4,250 cents to the gateway and saves that same amount. (`4643f4e`) |
| Obadah Taha Al-Zuyood | I wrote the booking cases, including the smallest and largest ticket quantities and the calls we expect when a booking fails. (`4b7f98c`) | I supplied the calculator, customer types and initial tests in a ZIP. The calculator returns a percentage, so the booking code only needs to work out the charge. The two Java classes in my ZIP match the ones Faisal integrated. (`b816de9`) |
| Faisal Mo'tasem Khasawneh | I built the booking classes and interfaces (`7511f41`) and merged the TDD branch (`33574fc`). My separate JUnit revision (`3300547`) is on the implementation branch. | I split the inputs into blocks, ruled out the impossible combinations and chose six rows that cover all 15 feasible pairs. I automated those rows, connected the calculator to booking and checked that a 505-cent booking costs 470 cents after the discount. (`e76d1b5`) |
| Qusai Mohammed Ashour | I added the first report and documented the Git transfer, the reported test replay and our use of AI. (`581b584`, `fe243c5`, `0113727`) | **Automated Testing (DiscountCalculatorTest)** — I verified the JUnit 5 parameterized pair-wise automation (PW01–PW06), added boundary value tests (F07–F08) and exception-message assertions (F01–F04), removed the extra archive and verified command-line `mvn test` execution. (`ed02944`) |

## Authorship and review

The [AI log and nine-commit breakdown](AI_USE_LOG.md) separates ChatGPT’s Milestone 1 commits from the work listed above. The [replay record](Milestone-1-TDD-Git-and-AI-Conversation-Log.md) documents a later student check. The record does not identify the student who ran it.

In Milestone 2, the member named on a commit is the person who submitted it. Codex helped write the constructor and tests in `4643f4e` and drafted the contribution statements. Qusai supplied his own account of the automated testing work. The report cover lists the student IDs. Each member can confirm their contribution in the submission manifest after review.
