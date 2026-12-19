# Software Quality Management Implementation Using GitHub Projects
## Conference Management System (CMS) – Quality Report

| | |
|---|---|
| Course | Software Quality Management |
| Assignment | Group Assignment (20%) |
| Due Date | 23 December 2026 |
| Architecture | Microservice Architecture |
| Technology Stack | Angular, TypeScript, Spring Boot, Supabase (PostgreSQL) |
| GitHub Repository | `CMS-SQA-GroupName` – **TODO: add URL** |
| GitHub Project | `CMS_SQA_GroupName` – **TODO: add URL** |

> **Status note:** items marked **TODO** still need to be completed from the GitHub repository and project. Where this report contains simulated results, they are labelled as simulated and are not presented as actual test execution or actual code fixes.


## Group Contribution

| Member | Responsibilities | Contributions |
|---|---|---|
| Najman | Project Manager, Developer | **TODO: describe actual contributions** |
| Khai | Software Tester, Quality Reviewer | I created the six user stories US-01 to US-06 (#1 to #6) and logged the five defects BUG-01 to BUG-05 (#16 to #20). Three of them (BUG-01 to BUG-03) are real defects found by code review and are still open; two (BUG-04, BUG-05) are clearly labelled simulated defects used to demonstrate the workflow. As tester, I retested BUG-04 (#19), recorded the simulated fix as verified and closed it. I recorded a failed retest on BUG-05 (#20) and reopened it. I reviewed Sections 3 to 6 of this report against the code, the automated test results and the GitHub issues, and corrected statements that did not match, such as the claim that all defects were simulated. **TODO (Khai): add the manual UI test (Task B) and QA-01, QA-02 and QA-04 (#9, #10, #12) only if completed.** |

---

## 1. Introduction to the Conference Management System

The Conference Management System (CMS) is a proposed web-based system designed to support university academic conferences. It provides functions for managing user accounts, conference information, and conference participant registration.

This project demonstrates the implementation of Software Quality Management (SQM) using GitHub Projects. The platform is used to plan, organise, assign, track, and monitor software development and quality assurance activities.

The main focus of this assignment is software quality planning, quality assurance, quality control, defect management, and quality monitoring. A fully functional CMS is not required because the assignment focuses on demonstrating software quality management practices.

### 1.1 Project Objectives

- Demonstrate how GitHub Projects supports Software Quality Management.
- Organise and track user stories and quality-related activities.
- Establish a structured workflow for managing project tasks.
- Define clear team responsibilities.
- Monitor the progress of requirements and quality activities.
- Prepare a foundation for test cases, defect reports, and quality metrics.

### 1.2 Selected CMS Modules

| Module | Description | Quality Focus |
|---|---|---|
| User Management | Manages user registration, authentication, profiles, and role-based access control | Security, input validation, reliable authentication |
| Conference Management | Allows authorised organisers to create and update conference information | Data validation, data integrity, access control |
| Conference Registration | Manages participant registration for available conferences | Registration accuracy, duplicate-registration prevention, integration with other services |

### 1.3 System Architecture

The CMS uses a microservice architecture in which each service is responsible for a specific business function.

- **Frontend: Angular** – Provides the web interface for the users.
- **Frontend Language: TypeScript** – Used for Angular components, services, models, and client-side logic.
- **Backend: Spring Boot** – Provides REST APIs and implements backend business logic.
- **Database: Supabase (PostgreSQL)** – Provides the PostgreSQL database used to store CMS data.

Proposed architecture components:

| Component | Responsibility |
|---|---|
| User Management Service | User accounts, authentication, and roles |
| Conference Management Service | Conference creation and information updates |
| Conference Registration Service | Participant registration and registration validation |
| API Gateway | Entry point that routes requests to the appropriate service |

The frontend communicates with the backend services through REST APIs. The backend services access the Supabase-hosted PostgreSQL database. This design separates business responsibilities and supports independent maintenance and testing of individual services. The architecture and technology stack are proposed for this assignment and do not imply that the services have been implemented or deployed.

---

## 2. Part A – Project Setup and Workflow Management

### 2.1 Repository and Project Setup (Task A1)

- Repository: `CMS-SQA-GroupName` – **TODO: add URL**
- Project: `CMS_SQA_GroupName` – **TODO: add URL**
- The repository is linked to the project.
- Both members are added as collaborators. **TODO: confirm and add screenshot**

**Screenshot:** `screenshots/project-board.png` – **TODO: add screenshot and one-sentence explanation**

### 2.2 Team Responsibilities

These are team responsibilities, not separate GitHub permission roles. Each member holds two responsibilities.

| Responsibility | Member | Duties |
|---|---|---|
| Project Manager | Najman | Maintains the SQA Plan and board, plans the schedule, triages defects, prepares the final quality report |
| Developer | Najman | Implements user stories and automated tests, opens pull requests, fixes assigned defects |
| Software Tester | Khai | Designs and executes test cases, logs defects, retests fixes, runs regression tests |
| Quality Reviewer | Khai | Maintains documentation, collects and analyses quality metrics, prepares weekly status reports |

Pull requests are reviewed by Najman so that no one approves their own work.

### 2.3 Workflow Configuration (Task A2)

The project board uses a custom **Status** field:

`To Do → In Progress → Code Review → Testing → Done`

| Stage | Purpose | Contribution to Software Quality |
|---|---|---|
| To Do | Work is accepted, scoped, assigned, and has reviewed acceptance criteria | Prevents unclear or unowned work from starting |
| In Progress | Work is under way | Shows who is working on what and highlights bottlenecks |
| Code Review | A peer reviews the change against the review checklist in `SQA_PLAN.md` | Finds defects early, before testing |
| Testing | The tester verifies the work against test cases and acceptance criteria | Confirms requirements are met; failed items return to In Progress |
| Done | Work is verified and complete | Only verified work is counted as complete |

**Screenshot:** `screenshots/project-board.png` – **TODO: add screenshot of configured workflow**

### 2.4 Initial Product Backlog (Task A3)

| ID | Module | User Story | Priority | Assignee | Status |
|---|---|---|---|---|---|
| US-01 | User Management | As a new user, I want to register an account so that I can access the CMS. | High | Najman | To Do |
| US-02 | User Management | As a registered user, I want to log in securely so that I can access functions permitted by my role. | High | Najman | To Do |
| US-03 | Conference Management | As a conference organiser, I want to create a conference so that participants can discover and register for it. | High | Najman | To Do |
| US-04 | Conference Management | As a conference organiser, I want to update conference information so that participants see accurate details. | Medium | Najman | To Do |
| US-05 | Conference Registration | As an authenticated participant, I want to register for an available conference so that I can attend the event. | High | Najman | To Do |
| US-06 | Conference Registration | As a participant, I want the system to prevent duplicate registrations so that my attendance record remains accurate. | Medium | Najman | To Do |

The acceptance criteria for each story are in Section 3.2 of `SQA_PLAN.md` and in each GitHub issue.

> The Status column shows the initial state. **TODO: update to match the board at submission time.**

**Screenshot:** `screenshots/backlog.png` – **TODO: add screenshot and one-sentence explanation**

---

## 3. Part B – Software Quality Planning and Assurance

### 3.1 Software Quality Objectives (Task B1)

Three quality objectives are defined for the three selected modules: User Management, Conference Management, and Conference Registration.

#### Security

**Objective:** Ensure that only authorised users can access system functions and confidential conference information.

**Why it is important:** The CMS stores personal account information and conference data. Unauthorised access could compromise user privacy and the integrity of conference and registration records.

**Application to the modules:**

- **User Management:** Users can only access functions permitted by their role. Login is secure, and error messages do not reveal sensitive information.
- **Conference Management:** Only authorised organisers can create or update conferences.
- **Conference Registration:** Only authenticated participants can register for conferences.

**Verification and measurement:** Role-based access control testing, negative tests for unauthorised actions (TC-02, TC-09), and the access-control test pass rate.

**Target:** 100% of access-control test cases pass, with no unauthorised access.

#### Reliability

**Objective:** Ensure that the CMS processes accounts, conference data, and registrations consistently without losing or corrupting information.

**Why it is important:** Organisers depend on accurate conference information, and participants depend on their registrations being recorded correctly.

**Application to the modules:**

- **User Management:** Account data is stored consistently and duplicate emails are rejected.
- **Conference Management:** Conference details are saved and updated correctly, and duplicate conference codes are rejected.
- **Conference Registration:** Each registration is linked to the correct participant and conference, and duplicate registrations are prevented.

**Verification and measurement:** Repeated create/update/register tests, checking that saved data is correct after reopening, invalid input tests, the valid transaction success rate, and the number of data-loss incidents.

**Target:** At least 99% of valid transactions succeed, with zero data-loss incidents.

#### Usability

**Objective:** Ensure that users can complete their main tasks easily, with minimal confusion and errors.

**Why it is important:** The CMS is used by people with different levels of technical knowledge. Clear forms and messages reduce user errors.

**Application to the modules:**

- **User Management:** Clear registration and login forms with helpful validation messages.
- **Conference Management:** Clear forms with understandable validation errors.
- **Conference Registration:** Clear confirmation, and a clear explanation when a registration is rejected or duplicated.

**Verification and measurement:** Usability testing with representative users, task completion rate, and user ratings.

**Target:** At least 90% of users complete the main tasks unassisted, and the average rating is at least 4 out of 5.

| Quality Attribute | Measurement | Target |
|---|---|---|
| Security | Access-control test pass rate | 100% |
| Reliability | Valid transaction success rate; data-loss incidents | At least 99%; 0 |
| Usability | Task completion rate; average rating | At least 90%; at least 4/5 |

### 3.2 Software Quality Assurance Plan (Task B2)

The full plan is in [`SQA_PLAN.md`](SQA_PLAN.md). It covers the project overview, quality objectives, selected modules, QA activities, team responsibilities, testing strategy, defect management procedures, and quality monitoring and reporting procedures.

> **TODO (review finding):** `SQA_PLAN.md` in the repository currently contains a copy of the test cases (it starts with "PART B – TASK B3: DEVELOP TEST CASES"), not the SQA plan. The real plan must be committed before submission. Section 2.4 and the QA issues #9 to #14 also refer to "Section 3.2 of `SQA_PLAN.md`", which does not exist yet.

**QA tasks** (GitHub Issues #9 to #14, each linked to a user story in its description):

| QA Task | Issue | Title | Linked User Story | Owner |
|---|---|---|---|---|
| QA-01 | #9 | Review user registration requirements and validation rules | US-01 (#1) | Khai |
| QA-02 | #10 | Review authentication and access-control requirements | US-02 (#2) | Khai |
| QA-03 | #11 | Verify input validation and duplicate conference code rule | US-03 (#3) | Najman |
| QA-04 | #12 | Review conference update authorisation requirements | US-04 (#4) | Khai |
| QA-05 | #13 | Prepare test cases for conference registration | US-05 (#5) | Najman |
| QA-06 | #14 | Verify duplicate registration prevention rules | US-06 (#6) | Najman |

> **TODO (review finding):** on GitHub, issues #9 to #14 have no Issue Type set and no `qa-task` label, even though the label exists. Set Issue Type = QA Task (or add the `qa-task` label) so the QA tasks can be counted in the charts.

**Screenshot:** `screenshots/qa-tasks.png` – **TODO: add screenshot showing the QA task issues and their links to user stories**

### 3.3 Test Cases (Task B3)

Ten test cases are documented in [`TEST_CASES.md`](TEST_CASES.md) and cover all six user stories. All ten were run as automated API tests on 2026-12-19 using `mvn test` (26 backend tests in total, 0 failures). The test methods are named after the test cases (`tc01_...` to `tc10_...`) in `AuthApiTest`, `ConferenceApiTest` and `RegistrationApiTest`. The tests call the REST API against an in-memory H2 database. They do not cover the Angular user interface or the live Supabase database, so test-case steps that check the screen (for example, "a confirmation message is displayed" or "the Edit option is not available") are not verified by them.

> **TODO (review finding):** `TEST_CASES.md` has not been updated. It still says the CMS "has not been implemented", and it lists 6 Pass (Simulated) and 4 Not Tested. This contradicts the table below. Update the Actual Result and Test Status of each test case to match the automated run.

| Status | Count |
|---|---|
| Pass (Automated) | 10 |
| Fail | 0 |
| Not Tested | 0 |

> **Note:** the system is a simplified monolith (Spring Boot with feature packages), not the microservice design proposed in Section 1.3. This is a deliberate simplification for the assignment.

### 3.4 Quality Tracking Configuration (Task B4)

| Field | Values | How It Supports Quality Management |
|---|---|---|
| Issue Type | User Story, QA Task, Test Case, Bug | Separates requirements, QA activities, tests, and defects so each can be counted and charted |
| Severity | Critical, Major, Minor | Measures the impact of a defect and supports prioritisation |
| Priority | High, Medium, Low | Controls the order of work |
| Test Status | Pass, Fail, Not Tested | Shows test progress and pass rate |

**Screenshot:** **TODO: add screenshot of configured labels and custom fields**

> **TODO (review finding):** the issues on GitHub do not yet match this table. Only BUG-01 to BUG-05 (#16 to #20) have an Issue Type (Bug). The user stories (#1 to #6) and QA tasks (#9 to #14) have none, and no issue uses the Test Case type. Priority is recorded with labels (`High priority`, `Medium priority`), but there is no `Low priority` label, and none of the defects #16 to #20 has a priority label yet. Severity is recorded with the `Critical`, `Major` and `Minor` labels on all five defects.

---

## 4. Part C – Defect Management and Quality Control

> Five defects are logged. **BUG-01 to BUG-03 are real defects** found by code review and confirmed in the source code. They have not been fixed. **BUG-04 and BUG-05 are simulated defects**, marked `[SIMULATED]` in their titles, and their "fixes" and retests are simulated workflow demonstrations, not actual code changes.

### 4.1 Defect Reports (Task C1)

Five defects are logged as GitHub Issues (Issue Type: Bug). Each contains: title, description, steps to reproduce, expected result, actual or simulated result, severity, priority, assignee, status, and a related user story or test case.

| Defect ID | Issue | Title | Real / Simulated | Severity | Priority | Related Story / Test Case | Assignee | Status (20 Dec 2026) |
|---|---|---|---|---|---|---|---|---|
| BUG-01 | #16 | Logout does not end the server session | Real | Major | High | US-02 / TC-02 | Najman | Open (To Do) |
| BUG-02 | #17 | No limit on repeated failed login attempts | Real | Critical | High | US-02 / TC-02 | Najman | Open (To Do) |
| BUG-03 | #18 | Conference update accepts a start date in the past | Real | Minor | Medium | US-04 / TC-04 | Najman | Open (To Do) |
| BUG-04 | #19 | [SIMULATED] Registration confirmation message not shown | Simulated | Minor | Low | US-05 / TC-05 | Najman | Closed (Done) |
| BUG-05 | #20 | [SIMULATED] Organiser cannot reopen registration after closing it | Simulated | Major | High | US-04 / TC-04 | Najman | Open (reopened after failed retest) |

> **TODO:** the Priority column shows the planned priorities. Add the matching priority labels to #16 to #20 on GitHub (and create a `Low priority` label for BUG-04), or set the Priority project field. Update the Status column before submission.

**Screenshot:** `screenshots/defect-tracking.png` – **TODO**

### 4.2 Defect Workflow Demonstration (Task C2)

**TODO:** show at least one defect moving through `To Do → In Progress → Code Review → Testing → Done`, and at least one defect that **fails verification in Testing and is returned to In Progress** (labelled `reopened`). State clearly that these transitions are simulated.

### 4.3 Defect Prioritisation (Task C3)

**TODO:** select two defects with different severity levels and explain:

1. Why each was assigned its severity level.
2. Which defect should be resolved first.
3. How prioritisation contributes to software quality.
4. How GitHub Projects helps the team monitor unresolved defects.

---

## 5. Part D – Quality Monitoring, Metrics and Reporting

> **TODO:** this section is completed after the issues exist. Metric values must be calculated from the real counts in the GitHub project. They mix real and simulated defects: BUG-01 to BUG-03 are real, while BUG-04 and BUG-05 and all closures and reopenings so far are simulated. State this next to each metric.

### 5.1 Quality Monitoring Charts (Task D1)

At least two charts from GitHub Projects Insights (for example, Issues by Status and Issues by Type).

**Screenshot:** `screenshots/quality-charts.png` – **TODO: add charts and an explanation of what each indicates**

### 5.2 Software Quality Metrics (Task D2)

| Metric | Formula | Values | Result |
|---|---|---|---|
| Defect-to-Story Ratio | Total defects / total user stories | **TODO** | **TODO** |
| Defect Closure Rate | (Closed defects / total reported defects) × 100% | **TODO** | **TODO** |
| Defect Reopen Rate | (Reopened defects / closed defects) × 100% | **TODO** | **TODO** |

Notes:

- The Defect-to-Story Ratio is a ratio of defects to user stories. It is not traditional defect density per unit of software size.
- Each reopened defect is counted once in the reporting period. The Reopen Rate denominator is the defects that reached the closed state in that period.

**TODO:** explain the meaning of each metric and how it helps evaluate the quality management process.

### 5.3 Software Quality Performance Summary (Task D3)

**TODO:** address the following, distinguishing simulated results from actual project performance:

1. Current status of QA activities.
2. Number and severity of reported defects.
3. Progress of defect resolution.
4. Interpretation of the three metrics.
5. Recommendations for improving the quality of the CMS.

---

## 6. Conclusion

**TODO:** write after Parts C and D are complete. It should summarise how GitHub Projects supported quality planning, assurance, defect management, and monitoring, and state the limitations of using a proposed system and simulated results.

## 7. References

1. GitHub Docs – About Projects. https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/about-projects
2. GitHub Docs – About Issues. https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/about-issues
3. GitHub Docs – Viewing Insights for Projects. https://docs.github.com/en/issues/planning-and-tracking-with-projects/viewing-insights-from-your-project
4. ISO/IEC 25010 – Systems and Software Quality Models.

## 8. Appendix – Supporting Screenshots

**TODO:** list each screenshot in `screenshots/` with a brief caption explaining what it shows.

| File | Description |
|---|---|
| `screenshots/project-board.png` | **TODO** |
| `screenshots/backlog.png` | **TODO** |
| `screenshots/qa-tasks.png` | **TODO** |
| `screenshots/defect-tracking.png` | **TODO** |
| `screenshots/quality-charts.png` | **TODO** |
