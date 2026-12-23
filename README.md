# Software Quality Management Implementation Using GitHub Projects
## Conference Management System (CMS) – Quality Report

| | |
|---|---|
| Course | Software Quality Management |
| Assignment | Group Assignment (20%) |
| Due Date | 23 December 2026 |
| Architecture | Monolith (Spring Boot feature packages). A microservice design was proposed but not implemented (see Section 1.3) |
| Technology Stack | Angular, TypeScript, Spring Boot, Supabase (PostgreSQL) |
| GitHub Repository | https://github.com/NajmanIQ/CMS_SQA_GroupName |
| GitHub Project | https://github.com/users/NajmanIQ/projects/1 |

> **Evidence note:** the three selected modules were implemented. Test results come from automated API tests and a manual test of the user interface. Defects BUG-04 and BUG-05 are **simulated** demonstration scenarios and are labelled `[SIMULATED]`. All other defects (BUG-01, BUG-02, BUG-03, BUG-06) are real findings. Simulated items are never presented as real code defects or real fixes.

## Group Contribution

| Member | Responsibilities | Contributions |
|---|---|---|
| Najman | Project Manager, Developer | Set up the GitHub repository, project board, workflow, labels and custom fields. Wrote the SQA Plan and test cases. Implemented the User Management, Conference Management and Conference Registration modules (Spring Boot backend, Supabase database, Angular frontend) and the 33 automated tests. Fixed BUG-01 (server-side logout), BUG-02 (login attempt limit), BUG-03 (date validation on conference update) and BUG-06 (project workflow settings). Moved defects through In Progress and Code Review, produced the Insights charts and metrics, and prepared this report. |
| Khai | Software Tester, Quality Reviewer | Logged the defect reports BUG-01 to BUG-06 (issues #16 to #21). Carried out the 11-step manual test of the user interface and recorded the results with screenshots. Retested fixes and moved the defects through Testing to Done, including the failed retest of BUG-05 that was returned to In Progress with the `reopened` label. Owner of QA tasks QA-01, QA-02 and QA-04. Reviewed the report. |

---

## 1. Introduction to the Conference Management System

The Conference Management System (CMS) is a web-based system designed to support university academic conferences. It provides functions for managing user accounts, conference information, and conference participant registration.

This project demonstrates the implementation of Software Quality Management (SQM) using GitHub Projects. The platform is used to plan, organise, assign, track, and monitor software development and quality assurance activities.

The main focus of this assignment is software quality planning, quality assurance, quality control, defect management, and quality monitoring. The assignment does not require a working CMS. The group nevertheless implemented three modules so that the quality activities could be applied to real software.

### 1.1 Project Objectives

- Demonstrate how GitHub Projects supports Software Quality Management.
- Organise and track user stories and quality-related activities.
- Establish a structured workflow for managing project tasks.
- Define clear team responsibilities.
- Monitor the progress of requirements and quality activities.
- Produce test cases, defect reports, and quality metrics based on a working system.

### 1.2 Selected CMS Modules

| Module | Description | Quality Focus |
|---|---|---|
| User Management | Manages user registration, authentication and role-based access control | Security, input validation, reliable authentication |
| Conference Management | Allows authorised organisers to create and update conference information | Data validation, data integrity, access control |
| Conference Registration | Manages participant registration for available conferences | Registration accuracy, duplicate-registration prevention |

### 1.3 System Architecture

| Layer | Technology |
|---|---|
| Frontend | Angular 22 and TypeScript (standalone components, signals) |
| Backend | Spring Boot 4 (Java 21), REST API |
| Database | Supabase (PostgreSQL) |
| Tests | JUnit and MockMvc (backend, in-memory H2 database), Vitest (frontend) |

The three modules are implemented as one Spring Boot application with separate feature packages (`user`, `auth`, `conference`, `registration`). The frontend calls the REST API, and the backend stores data in Supabase PostgreSQL.

**Simplification:** the original design proposed separate microservices with an API Gateway. This was **not implemented**. A single application was chosen so that the three modules could be built, tested and delivered within the assignment period. The microservice design is a possible future step.

**Security measures implemented:** passwords are stored as BCrypt hashes; the login error message is the same for a wrong password and an unknown email; session tokens expire after 30 minutes; organiser-only actions return 403 for participants and 401 without login; self-registration always creates a participant account; the database password is supplied only through an environment variable and is never committed.

---

## 2. Part A – Project Setup and Workflow Management

### 2.1 Repository and Project Setup (Task A1)

- Repository: https://github.com/NajmanIQ/CMS_SQA_GroupName
- Project: https://github.com/users/NajmanIQ/projects/1
- The repository is linked to the project, and both members are collaborators on the repository.

![Project board](screenshots/project-board.png)

*The project board with the five workflow columns, showing the work items of the CMS project.*

### 2.2 Team Responsibilities

These are team responsibilities, not separate GitHub permission roles. Each member holds two responsibilities.

| Responsibility | Member | Duties |
|---|---|---|
| Project Manager | Najman | Maintains the SQA Plan and board, plans the schedule, triages defects, prepares the final quality report |
| Developer | Najman | Implements user stories and automated tests, fixes assigned defects |
| Software Tester | Khai | Designs and executes test cases, logs defects, retests fixes, runs manual tests |
| Quality Reviewer | Khai | Reviews documentation, checks quality metrics, reviews the report |

The Developer does not retest or close his own fixes. The Tester retests every fix and moves it to Done.

### 2.3 Workflow Configuration (Task A2)

The project board uses a custom **Status** field:

`To Do → In Progress → Code Review → Testing → Done`

| Stage | Purpose | Contribution to Software Quality |
|---|---|---|
| To Do | Work is accepted, scoped, assigned, and has reviewed acceptance criteria | Prevents unclear or unowned work from starting |
| In Progress | Work is under way | Shows who is working on what and highlights bottlenecks |
| Code Review | The change is reviewed against the checklist in `SQA_PLAN.md` | Finds defects early, before testing |
| Testing | The tester verifies the work against test cases and acceptance criteria | Confirms requirements are met; failed items return to In Progress |
| Done | Work is verified and complete; the issue is closed | Only verified work is counted as complete |

The built-in project workflows were configured so that closing an issue sets its status to **Done**, and reopening an issue sets it to **In Progress**. During the defect exercise the team found that these workflows had been set to Code Review by mistake. This was logged and fixed as BUG-06 (Section 4).

### 2.4 Product Backlog (Task A3)

| ID | Module | User Story | Priority | Assignee | Status |
|---|---|---|---|---|---|
| US-01 | User Management | As a new user, I want to register an account so that I can access the CMS. | High | Najman | Done |
| US-02 | User Management | As a registered user, I want to log in securely so that I can access functions permitted by my role. | High | Najman | Done |
| US-03 | Conference Management | As a conference organiser, I want to create a conference so that participants can discover and register for it. | High | Najman | Done |
| US-04 | Conference Management | As a conference organiser, I want to update conference information so that participants see accurate details. | Medium | Najman | Done |
| US-05 | Conference Registration | As an authenticated participant, I want to register for an available conference so that I can attend the event. | High | Najman | Done |
| US-06 | Conference Registration | As a participant, I want the system to prevent duplicate registrations so that my attendance record remains accurate. | Medium | Najman | Done |

The acceptance criteria for each story are in `SQA_PLAN.md` and in each GitHub issue. The status column shows the board on 20 December 2026.

![Backlog](screenshots/backlog.png)

*The project table showing the user stories with their status, test status and story points.*

---

## 3. Part B – Software Quality Planning and Assurance

### 3.1 Software Quality Objectives (Task B1)

Three quality objectives are defined for the three selected modules.

#### Security

**Objective:** Ensure that only authorised users can access system functions and confidential conference information.

**Why it is important:** The CMS stores personal account information and conference data. Unauthorised access could compromise user privacy and the integrity of conference and registration records.

**Application to the modules:**

- **User Management:** Users can only access functions permitted by their role. Login is secure, and error messages do not reveal sensitive information.
- **Conference Management:** Only authorised organisers can create or update conferences.
- **Conference Registration:** Only authenticated participants can register for conferences.

**Verification and measurement:** Role-based access control tests and negative tests for unauthorised actions (TC-02, TC-09), and the access-control test pass rate.

**Target:** 100% of access-control test cases pass, with no unauthorised access.

#### Reliability

**Objective:** Ensure that the CMS processes accounts, conference data, and registrations consistently without losing or corrupting information.

**Why it is important:** Organisers depend on accurate conference information, and participants depend on their registrations being recorded correctly.

**Application to the modules:**

- **User Management:** Account data is stored consistently and duplicate emails are rejected.
- **Conference Management:** Conference details are saved and updated correctly, and duplicate conference codes are rejected.
- **Conference Registration:** Each registration is linked to the correct participant and conference, and duplicate registrations are prevented.

**Verification and measurement:** Create, update and register tests, checking that saved data is correct after reading it back, invalid input tests, and the valid transaction success rate.

**Target:** At least 99% of valid transactions succeed, with zero data-loss incidents.

#### Usability

**Objective:** Ensure that users can complete their main tasks easily, with minimal confusion and errors.

**Why it is important:** The CMS is used by people with different levels of technical knowledge. Clear forms and messages reduce user errors.

**Application to the modules:**

- **User Management:** Clear registration and login forms with helpful validation messages.
- **Conference Management:** Clear forms with understandable validation errors.
- **Conference Registration:** Clear confirmation, and a clear explanation when a registration is rejected or duplicated.

**Verification and measurement:** Manual testing of the user interface, task completion and user ratings.

**Target:** At least 90% of users complete the main tasks unassisted, and the average rating is at least 4 out of 5.

| Quality Attribute | Measurement | Target |
|---|---|---|
| Security | Access-control test pass rate | 100% |
| Reliability | Valid transaction success rate; data-loss incidents | At least 99%; 0 |
| Usability | Task completion rate; average rating | At least 90%; at least 4/5 |

### 3.2 Software Quality Assurance Plan (Task B2)

The full plan is in [`SQA_PLAN.md`](SQA_PLAN.md). It covers the project overview, quality objectives, selected modules, QA activities, team responsibilities, testing strategy, defect management procedures, and quality monitoring and reporting procedures.

**QA tasks** (GitHub Issues with the label `qa-task`, each linked to a user story):

| QA Task | Title | Linked User Story | Owner | Status |
|---|---|---|---|---|
| QA-01 (#9) | Review user registration requirements and validation rules | US-01 (#1) | Khai | Done |
| QA-02 (#10) | Review authentication and access-control requirements | US-02 (#2) | Khai | Done |
| QA-03 (#11) | Verify input validation and duplicate conference code rule | US-03 (#3) | Najman | Done |
| QA-04 (#12) | Review conference update authorisation requirements | US-04 (#4) | Khai | Done |
| QA-05 (#13) | Prepare test cases for conference registration | US-05 (#5) | Najman | Done |
| QA-06 (#14) | Verify duplicate registration prevention rules | US-06 (#6) | Najman | Done |

![QA tasks](screenshots/qa-tasks.png)

*The six QA task issues, each linked to the user story it supports.*

### 3.3 Test Cases (Task B3)

Ten test cases are documented in [`TEST_CASES.md`](TEST_CASES.md) and cover all six user stories.

| Evidence | Result |
|---|---|
| Automated API tests (`mvn test`, 2026-12-20) | 33 tests run, 0 failures, 0 errors (includes tests named `tc01_` to `tc10_`, 2 regression tests for BUG-03 and 5 tests for the BUG-01 and BUG-02 fixes) |
| Test cases TC-01 to TC-10 | 10 Pass (automated), 0 Fail, 0 Not Tested |
| Manual UI test by the Software Tester (11 steps) | 11 Pass |

The automated tests call the REST API against an in-memory H2 database. They do **not** cover the Angular user interface or the live Supabase database. The user interface was covered by the manual test only.

### 3.4 Quality Tracking Configuration (Task B4)

| Field | Values | How It Supports Quality Management |
|---|---|---|
| Labels `qa-task`, `bug`, `defect` | Mark QA tasks and defects (user stories are the items without these labels) | Separate requirements, QA activities and defects so each can be counted and charted |
| Severity (project field) | Critical, Major, Minor | Measures the impact of a defect and supports prioritisation |
| Priority (labels) | High priority, Medium priority, Low priority | Controls the order of work |
| Test Status (project field) | Pass, Fail, Not Tested | Shows test progress and pass rate |
| Story Points (project field) | Number | Estimates the size of each item |
| `reopened` label | Marks a defect returned from Testing | Used for the Defect Reopen Rate |

![Labels](screenshots/labels-fields.png)

*The configured labels, with the project fields shown in the table above.*

> **Note:** the SQA Plan proposes GitHub Issue Types. In the finished project the work items are separated by **labels** (`qa-task`, `bug`, `defect`), together with the project fields above, because labels can be filtered in Insights. Priority and severity are recorded with labels (`High priority`, `Medium priority`, `Low priority`, `Critical`, `Major`, `Minor`).

---

## 4. Part C – Defect Management and Quality Control

Six defects were logged as GitHub Issues (`#16` to `#21`) by the Software Tester. **BUG-01, BUG-02, BUG-03 and BUG-06 are real defects.** BUG-01 and BUG-02 were found by code review, BUG-03 by code review, and BUG-06 during the defect workflow exercise. **BUG-04 and BUG-05 are simulated** demonstration scenarios and are labelled `[SIMULATED]`. The assignment allows simulated defects, but the group also reported the real ones so that the quality results are honest.

### 4.1 Defect Reports (Task C1)

Each defect issue contains a description, steps to reproduce, expected result, actual result, severity, priority, assignee, status, and a related user story or test case.

| Defect ID | Issue | Title | Real / Simulated | Severity | Priority | Related Story / Test Case | Assignee | Final Status |
|---|---|---|---|---|---|---|---|---|
| BUG-01 | #16 | Logout does not end the server session | Real | Major | High | US-02 / TC-02 | Najman | Done (fixed) |
| BUG-02 | #17 | No limit on repeated failed login attempts | Real | Critical | High | US-02 / TC-02 | Najman | Done (fixed) |
| BUG-03 | #18 | Conference update accepts a start date in the past | Real | Minor | Medium | US-04 / TC-04 | Najman | Done (fixed) |
| BUG-04 | #19 | [SIMULATED] Registration confirmation message not shown | Simulated | Minor | Low | US-05 / TC-05 | Najman | Done |
| BUG-05 | #20 | [SIMULATED] Organiser cannot reopen registration after closing it | Simulated | Major | High | US-04 / TC-04 | Najman | Done (reopened once) |
| BUG-06 | #21 | Project workflow closes issues at Code Review instead of Done | Real (process) | Major | Medium | Project process | Najman | Done (fixed) |

![Defect tracking](screenshots/defect-tracking.png)

*The project table showing all defects with status, severity, test status and story points.*

**Real defects in short:**

- **BUG-01:** there is no logout endpoint, so a token still works after logout until it expires (30 minutes). Found by code review. **Fixed** by adding `POST /api/auth/logout`, which removes the token from the server session store, and the Angular logout now calls it.
- **BUG-02:** the login endpoint has no rate limit or lockout, so passwords can be guessed without limit. Found by code review. **Fixed** with a login attempt limiter: after 5 wrong passwords for one email within 15 minutes, login is locked for 5 minutes (HTTP 429 with a `Retry-After` header). Five new automated tests cover both fixes.
- **BUG-03:** creating a conference rejected a past start date but updating one did not. **Fixed** by adding the check to the update (keeping the existing date is still allowed), with two new automated tests. The suite passes with 33 tests after all three fixes.
- **BUG-06:** two project workflows were set to Code Review instead of Done, so issues closed before testing and closed items showed the wrong status. **Fixed** by changing the workflow settings.

### 4.2 Defect Workflow Demonstration (Task C2)

The workflow is `To Do → In Progress → Code Review → Testing → Done`. The Developer moves items to In Progress and Code Review. The Tester moves them to Testing and then to Done.

| Defect | Path | Type of evidence |
|---|---|---|
| BUG-04 | To Do → In Progress → Code Review → Testing → Done | Simulated defect; the workflow transitions are real and recorded in the issue timeline |
| BUG-05 | To Do → In Progress → Code Review → Testing → **In Progress** (retest failed, label `reopened`) → Code Review → Testing → Done | Simulated defect; the failed retest ("Retest failed. Registration still closed (simulated).") and the transitions are recorded in the issue timeline |
| BUG-03 | To Do → In Progress → Code Review → Testing → Done | Real defect, real fix, retested by the Tester |
| BUG-06 | To Do → In Progress → Code Review → Testing → Done | Real defect, real fix (workflow settings), retested by the Tester |

The timelines of BUG-04 and BUG-05 also show the BUG-06 workflow fault: before it was fixed, closing an issue or moving it to Code Review changed the status automatically, and the Tester corrected the status by hand.

For the simulated defects the *fix* is a demonstration, not a code change. The workflow moves, comments and labels are real GitHub activity.

### 4.3 Defect Prioritisation (Task C3)

The two defects compared are **BUG-02 (Critical)** and **BUG-04 (Minor, simulated)**.

1. **Why each severity was assigned.**
   - BUG-02 is **Critical** because an attacker can try unlimited passwords for any account. This is a security weakness that could expose personal data and conference records, and it violates the Security quality objective.
   - BUG-04 is **Minor** because registration still works. Only the confirmation message is missing, which is a usability inconvenience and does not damage data or security.
2. **Which to resolve first.** BUG-02, because a Critical security defect has the highest risk and no workaround. BUG-04 can wait until the critical and major defects are handled.
3. **How prioritisation contributes to software quality.** Fixing the highest-risk defects first reduces the chance that serious problems reach users. It also keeps limited team time focused on the quality objectives (Security first) and avoids spending effort on low-impact issues while serious ones remain open.
4. **How GitHub Projects helps monitor unresolved defects.** The table and board show every defect's status, severity and assignee in one place. The Severity field and the `defect` filter produce the Insights charts, which show how many defects are still open by severity. Items that fail verification return to In Progress with the `reopened` label, so they do not disappear.

---

## 5. Part D – Quality Monitoring, Metrics and Reporting

All values come from the project board on 20 December 2026. The data includes two simulated defects (BUG-04 and BUG-05), which are counted because they are on the board. Metric values are therefore partly based on simulated defects.

### 5.1 Quality Monitoring Charts (Task D1)

Three charts were created with GitHub Projects Insights, all filtered by `label:defect` (6 defects).

![Quality charts](screenshots/quality-charts.png)

| Chart | What it shows | What it indicates |
|---|---|---|
| Defects by Severity | Critical 1, Major 3, Minor 2 | Half of the defects are Major. There is one Critical defect (BUG-02), which needs attention first. |
| Defects by Status | Done 6 | All six defects are resolved. No defect is open. |
| Defect Severity by Status | Done: 1 Critical, 3 Major and 2 Minor | Every defect, including the Critical one, is closed. The earlier version of this chart (4 Done, 2 To do) showed the Critical and one Major defect still open before BUG-01 and BUG-02 were fixed. |

### 5.2 Software Quality Metrics (Task D2)

| Metric | Formula | Values | Result |
|---|---|---|---|
| Defect-to-Story Ratio | Total defects / total user stories | 6 / 6 | **1.00** |
| Defect Closure Rate | (Closed defects / total reported defects) × 100% | 6 / 6 | **100%** |
| Defect Reopen Rate | (Reopened defects / closed defects) × 100% | 1 / 6 | **16.7%** |

Notes:

- The Defect-to-Story Ratio is a ratio of defects to user stories. It is not traditional defect density per unit of software size.
- Each reopened defect is counted once. The Reopen Rate denominator is the defects that reached the closed state. The reopened defect is BUG-05.

**Meaning of the metrics:**

- **Defect-to-Story Ratio (1.00):** on average, there is one defect per user story. This is only a rough indicator because the team is small, two of the six defects are simulated, and one (BUG-06) is a process defect and not a product defect. Only three defects (BUG-01, BUG-02, BUG-03) are about the product code.
- **Defect Closure Rate (100%):** all reported defects are closed. It measures how well the team resolves defects. The rate was 66.7% (4 of 6) until BUG-01 and BUG-02 were fixed and verified.
- **Defect Reopen Rate (16.7%):** one of six closed defects (BUG-05) failed its retest and was reopened. It measures the quality of fixes and testing. A low and falling rate means fixes pass verification the first time.

### 5.3 Software Quality Performance Summary (Task D3)

1. **Status of QA activities.** All six QA tasks (QA-01 to QA-06) are Done. All ten test cases pass as automated API tests (33 tests in total, 0 failures) and the 11-step manual test of the user interface passed. All six user stories are Done.
2. **Reported defects.** Six defects were reported: 1 Critical (BUG-02), 3 Major (BUG-01, BUG-05, BUG-06) and 2 Minor (BUG-03, BUG-04). Four are real (BUG-01, BUG-02, BUG-03, BUG-06) and two are simulated (BUG-04, BUG-05).
3. **Progress of defect resolution.** All six defects are Done and closed. BUG-01 and BUG-02 were the last to be fixed, each with automated tests.
4. **Interpretation of the metrics.** The ratio of 1.00 and the closure rate of 100% show a team that finds and resolves defects. The quality target in the SQA Plan, *open Critical and Major defects = 0*, is **met** because no defect is open. The reopen rate of 16.7% shows that one fix needed a second attempt.
5. **Recommendations.**
   - Add automated tests for the Angular user interface (for example end-to-end tests), because the current automated tests do not cover it.
   - Run the test suite automatically on every push with GitHub Actions, and require a reviewed pull request before merging.
   - Measure the Usability objective with real users. The manual test was done by the two team members only, so the 90% task completion and 4/5 rating targets have not been measured.
   - Replace the in-memory session store with a persistent one if the application is ever run on more than one server.

---

## 6. Conclusion

GitHub Projects supported every stage of quality management in this project. The board and its Status field gave the team a clear workflow from planning to verified completion. The user stories, QA tasks and test cases were linked, so every requirement had a quality activity and a test. Defects were logged as issues with severity, priority and status, and the Insights charts and metrics showed the current quality position at a glance.

The exercise also showed the value of independent testing. The Tester's work exposed a real fault in the project's own workflow settings (BUG-06), and the failed retest of BUG-05 showed how a defect is returned and tracked until it passes.

**Limitations.** The CMS was built as a simplified monolith, not the proposed microservice design, and only three modules were implemented. The automated tests cover the API and business rules, not the Angular user interface or the live Supabase database. Two of the six defects are simulated, so the metrics are partly based on simulated data. The team has two members, so the metrics are small-sample indicators and not statistically reliable. Usability and performance were not measured with real users. The login attempt limit and the session store are held in memory, so they reset when the server restarts and would not work across several servers.

## 7. References

1. GitHub Docs – About Projects. https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/about-projects
2. GitHub Docs – About Issues. https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/about-issues
3. GitHub Docs – Viewing Insights for Projects. https://docs.github.com/en/issues/planning-and-tracking-with-projects/viewing-insights-from-your-project
4. ISO/IEC 25010 – Systems and Software Quality Models.

## 8. Appendix – Supporting Screenshots

| File | Description |
|---|---|
| `screenshots/project-board.png` | The project board with the five workflow columns |
| `screenshots/backlog.png` | The project table with the user stories and their fields |
| `screenshots/qa-tasks.png` | The six QA task issues linked to user stories |
| `screenshots/labels-fields.png` | The configured labels and project fields |
| `screenshots/defect-tracking.png` | All defects with status, severity and story points |
| `screenshots/quality-charts.png` | The three Insights charts (severity, status, severity by status) |
| `screenshots/chart-defects-by-severity.png` | Chart: defects by severity |
| `screenshots/chart-defects-by-status.png` | Chart: defects by status |
| `screenshots/chart-severity-by-status.png` | Chart: defect severity by status |
| `screenshots/app-participant.png` | The application as a participant |
| `screenshots/app-organiser.png` | The application as an organiser |

## 9. Appendix – Running the Project

**Run everything with Docker (recommended).** Install Docker Desktop, then from the repository root:

```
docker compose up --build
```

This starts three containers: a PostgreSQL database, the Spring Boot backend (http://localhost:8080) and the Angular frontend (http://localhost:4200). No Supabase account or secret is needed, because the database runs locally with a demo password that can be changed with `POSTGRES_PASSWORD`. Open http://localhost:4200 and register an account. To make an organiser, register a user and then run (replace the email):

```
docker compose exec db psql -U cms -d cms -c "UPDATE users SET role='ORGANISER' WHERE email='you@example.com';"
```

Log out and log in again to see the organiser buttons. Stop with `Ctrl + C`; `docker compose down -v` also deletes the local data.

The Docker setup was tested on 23 December 2026 (Docker Desktop on Windows): both images built, the three containers started, and a new account could be registered and could log in. The local database starts empty, so conferences are added by an organiser in the application.

**Without Docker – Backend** (Java 21 or later, Maven): set the database connection in the `SUPABASE_DB_URL` environment variable (never commit it), then run:

```
cd backend
mvn spring-boot:run
```

**Tests:** `mvn test` (uses an in-memory database, so no Supabase connection is needed).

**Frontend** (Node.js):

```
cd frontend
npm install
npm start
```

Then open http://localhost:4200. Self-registration creates a participant account. An organiser account is created by setting the `role` column of a user to `ORGANISER` in the database.
