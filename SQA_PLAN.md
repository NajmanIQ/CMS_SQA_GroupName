# Software Quality Assurance (SQA) Plan
## Conference Management System (CMS)

## 1. Project Overview

The Conference Management System (CMS) is a web-based system that supports university academic conferences. It provides functions for managing user accounts, conference information, and participant registration.

This project demonstrates Software Quality Management (SQM) using GitHub Projects. GitHub Issues and the GitHub Project board are used to plan, organise, assign, track, and monitor development and quality assurance activities. The focus is on planning, quality assurance, quality control, defect management, and quality monitoring. A fully functional CMS is not required.

### 1.1 Architecture

The CMS was designed as a microservice architecture. For this assignment the three selected modules were implemented as a single Spring Boot application with separate feature packages (a monolith), backed by a Supabase PostgreSQL database and an Angular frontend. The microservice design is a proposal and was not implemented.

| Component | Responsibility |
|---|---|
| User Management Service | User accounts, authentication, profiles, roles |
| Conference Management Service | Conference creation and information updates |
| Conference Registration Service | Participant registration and registration validation |
| API Gateway | Entry point that routes requests to the appropriate service |

The services communicate through defined APIs, which allows each service to be maintained and tested independently.

### 1.2 Scope of this Plan

**In scope:** the three selected modules, the API Gateway routing for those modules, and the six user stories listed in Section 3.1.

**Out of scope:** deployment, performance and load testing at production scale, and any module not listed in Section 3.

### 1.3 Simulated vs Actual Evidence

The three selected modules were implemented (backend, database and frontend). Test cases TC-01 to TC-10 were executed as **automated API tests** (first run 2026-12-19: 26 backend tests passed; second run 2026-12-20: 28 passed, including two regression tests for BUG-03; latest run 2026-12-20: 33 passed, including five tests for the BUG-01 and BUG-02 fixes). These tests cover the API and business rules, not the Angular user interface or the live database. The user interface was also checked by a manual test (11 steps) by the Software Tester.

Defects BUG-01 to BUG-03 and BUG-06 are **real** findings (from code review and from the defect workflow exercise). Defects marked **[SIMULATED]** (BUG-04 and BUG-05) are demonstration scenarios used to show the defect workflow. They are not actual code defects, and their fixes are not actual code fixes.

---

## 2. Software Quality Objectives

The objectives below are based on Task B1 and are applied to the three selected modules.

| Quality Attribute | Objective | Measurement | Target |
|---|---|---|---|
| Security | Only authorised users can access system functions and confidential information. | Access-control test pass rate | 100% of defined access-control test cases pass; no unauthorised access |
| Reliability | Registrations and conference data are processed consistently without loss or corruption. | Successful transaction rate; data-loss incidents | At least 99% of valid transactions succeed; zero data-loss incidents |
| Usability | Users can complete main tasks easily with minimal confusion and errors. | Task completion rate; user rating | At least 90% complete main tasks unassisted; average rating of at least 4 out of 5 |

### 2.1 Application to the Selected Modules

| Quality Attribute | User Management | Conference Management | Conference Registration |
|---|---|---|---|
| Security | Secure login, role-based access, no sensitive data in error messages | Only authorised organisers can create or update conferences | Only authenticated participants can register |
| Reliability | Account data stored consistently; duplicate emails rejected | Conference details saved and updated correctly; duplicate codes rejected | Registrations linked to the correct participant and conference; no duplicates |
| Usability | Clear registration and login forms with helpful validation messages | Clear forms with understandable validation errors | Clear confirmation and clear explanation of rejected or duplicate registrations |

---

## 3. Selected CMS Modules

| Module | Description | Quality Focus |
|---|---|---|
| User Management | User registration, authentication, profiles, role-based access control | Security, input validation, reliable authentication |
| Conference Management | Authorised organisers create and update conference information | Data validation, data integrity, access control |
| Conference Registration | Participant registration for available conferences | Registration accuracy, duplicate prevention, integration with other services |

### 3.1 User Stories Under Quality Assurance

| ID | Module | User Story | Priority | Assignee | Status |
|---|---|---|---|---|---|
| US-01 | User Management | As a new user, I want to register an account so that I can access the CMS. | High | Najman | Done |
| US-02 | User Management | As a registered user, I want to log in securely so that I can access functions permitted by my role. | High | Najman | Done |
| US-03 | Conference Management | As a conference organiser, I want to create a conference so that participants can discover and register for it. | High | Najman | Done |
| US-04 | Conference Management | As a conference organiser, I want to update conference information so that participants see accurate details. | Medium | Najman | Done |
| US-05 | Conference Registration | As an authenticated participant, I want to register for an available conference so that I can attend the event. | High | Najman | Done |
| US-06 | Conference Registration | As a participant, I want the system to prevent duplicate registrations so that my attendance record remains accurate. | Medium | Najman | Done |

> The Status column shows the initial state. It must be kept in sync with the GitHub Project board, which is the source of truth.

### 3.2 Acceptance Criteria

| Story | Acceptance Criteria |
|---|---|
| US-01 | 1. The user can enter name, email, and password. 2. Required fields and email format are validated. 3. A duplicate email address is rejected. 4. A successful registration message is displayed. |
| US-02 | 1. A registered user can log in with valid credentials. 2. Invalid credentials are rejected. 3. The user is directed to functions allowed by their role. 4. Error messages do not reveal sensitive information. |
| US-03 | 1. The organiser can enter conference information. 2. Required fields are validated. 3. The system prevents duplicate conference codes. 4. A successful creation message is displayed. |
| US-04 | 1. An authorised organiser can edit existing conference information. 2. Invalid or missing required values are rejected. 3. Saved changes are displayed correctly when the conference is reopened. 4. Unauthorised users cannot modify conference information. |
| US-05 | 1. Only an authenticated participant can register. 2. Registration is allowed only for an open, existing conference. 3. The registration is linked to the correct participant and conference. 4. A registration confirmation is displayed. |
| US-06 | 1. The system detects an existing registration for the same participant and conference. 2. A second attempt is rejected or handled idempotently. 3. No duplicate active registration record is created. 4. The participant is told they are already registered. |

Each user story's acceptance criteria form the basis of its test cases (see Section 6.5 and `TEST_CASES.md`).

---

## 4. Quality Assurance Activities

| # | Activity | Description | Output | Related Objective |
|---|---|---|---|---|
| 1 | Requirements review | Check each user story and its acceptance criteria for clarity, completeness, testability, and consistency | Review notes, clarified criteria | All |
| 2 | Design and API review | Review service boundaries, API contracts, and gateway routing for the three services | Review checklist | Security, Reliability |
| 3 | Code review | Pull request review against the checklist in Section 4.1 before merging | Approved pull requests | All |
| 4 | Test planning and case design | Derive test cases from acceptance criteria, including positive, negative, and boundary cases | Test case set | All |
| 5 | Test execution | Execute unit, API, integration, system, security, and usability tests | Test results | All |
| 6 | Defect management | Log, triage, fix, retest, and close defects using GitHub Issues | Defect log | All |
| 7 | Regression testing | Re-run affected tests after each fix or change | Regression results | Reliability |
| 8 | Quality monitoring | Track metrics and board progress; hold review meetings | Weekly quality report | All |
| 9 | Process review | Review what worked and what did not at the end of each cycle | Lessons learned | All |

### 4.1 Code and Document Review Checklist

- The change maps to a user story and its acceptance criteria.
- Inputs are validated (required fields, formats, lengths).
- Authentication and authorisation are enforced on protected operations.
- Error messages do not expose passwords or other sensitive information.
- Duplicate-handling rules are implemented (email, conference code, registration).
- Tests exist or have been updated for the change.
- Naming and structure follow the team's coding conventions.
- No secrets or credentials are committed to the repository.

### 4.2 Initial QA Tasks

Each QA task is created as a GitHub Issue (Issue Type: QA Task), added to the project board, and linked to a user story.

| QA Task | Title | Linked User Story | Owner |
|---|---|---|---|
| QA-01 | Review user registration requirements and validation rules | US-01 | Khai |
| QA-02 | Review authentication and access-control requirements | US-02 | Khai |
| QA-03 | Verify input validation and duplicate conference code rule | US-03 | Najman |
| QA-04 | Review conference update authorisation requirements | US-04 | Khai |
| QA-05 | Prepare test cases for conference registration | US-05 | Najman |
| QA-06 | Verify duplicate registration prevention rules | US-06 | Najman |

---

## 5. Team Responsibilities

The team has two members. Each member holds more than one responsibility, as allowed by the assignment. These are team responsibilities, not separate GitHub permission roles.

| Member | Responsibility | Duties |
|---|---|---|
| Najman | Project Manager | Maintain the SQA Plan and GitHub Project board; plan schedule; prepare the final quality report; run team meetings; triage defects |
| Najman | Developer | Implement user stories and automated tests; open pull requests; fix assigned defects |
| Khai | Software Tester | Design and execute test cases; record results; log defects; retest fixes; run regression tests |
| Khai | Quality Reviewer | Maintain documentation; collect and analyse quality metrics; prepare weekly quality status reports |

**Independence of review:** the Developer (Najman) does not retest or approve his own fixes. Khai, as Software Tester and Quality Reviewer, retests every fix and moves it to Done.

---

## 6. Testing Strategy

### 6.1 Approach

Testing is risk-based and driven by the acceptance criteria. Priority goes to security and data-integrity risks: authentication, access control, input validation, and duplicate prevention.

### 6.2 Test Levels

| Level | Purpose | Scope |
|---|---|---|
| Unit testing | Verify validation rules and business logic | Individual functions in each service |
| API testing | Verify request and response behaviour of each service | Service endpoints (for example, with Postman) |
| Integration testing | Verify interaction between services | Registration Service checking users and conferences; API Gateway routing |
| System testing | Verify end-to-end flows | Register account, log in, create conference, register for conference |
| Security testing | Verify access control and safe error handling | Role checks, invalid credentials, unauthorised updates |
| Usability testing | Verify ease of use | Main tasks with representative users |
| Regression testing | Confirm fixes did not break existing behaviour | Affected tests after each fix |

### 6.3 Test Techniques

- **Equivalence partitioning and boundary value analysis** for field validation (for example, email format, required fields, field lengths).
- **Negative testing** for invalid credentials, missing fields, duplicate data, and unauthorised actions.
- **Role-based access testing** across participant, organiser, and administrator roles.
- **Idempotency and repeat-request testing** for duplicate registration.
- **Exploratory testing** to find defects that scripted tests may miss.

### 6.4 Entry and Exit Criteria

| | Criteria |
|---|---|
| Entry | User story and acceptance criteria are reviewed and agreed; test cases are prepared; test environment is available |
| Exit | All planned test cases executed; 100% of access-control tests pass; at least 99% of valid transactions succeed; no open Critical or Major defects; all acceptance criteria verified |

### 6.5 Test Case Coverage by User Story

| Story | Key Test Conditions | Test Cases |
|---|---|---|
| US-01 Register account | Valid registration; missing required fields; invalid email format; duplicate email rejected; confirmation returned | TC-01, TC-07 |
| US-02 Log in | Valid credentials succeed; invalid credentials rejected; protected operation without login blocked; wrong-role access blocked; error messages leak no sensitive data | TC-02 |
| US-03 Create conference | Authorised organiser succeeds; required fields validated; duplicate conference code rejected; details stored; confirmation returned; unauthorised user blocked | TC-03, TC-08 |
| US-04 Update conference | Permitted fields updated; invalid or missing required values rejected; changes saved correctly; unauthorised user cannot modify | TC-04, TC-09 |
| US-05 Register for conference | Authenticated participant registers for open conference; closed or non-existent conference rejected; registration linked to correct participant and conference; confirmation returned | TC-05, TC-10 |
| US-06 Prevent duplicates | Existing registration detected; second attempt rejected or handled idempotently; no duplicate active record; response explains the outcome | TC-06 |

### 6.6 Test Environment and Tools

| Purpose | Tool |
|---|---|
| Issue, task, and board management | GitHub Issues and GitHub Projects |
| Version control and code review | GitHub (branches and pull requests) |
| API testing | Postman or equivalent |
| Test case documentation | `TEST_CASES.md` and GitHub Issues |
| Metrics and charts | GitHub Projects Insights or spreadsheet |

Automated tests run against the implemented API with an in-memory database. Manual tests check the user interface. Simulated results are labelled as simulated (Section 1.3).

---

## 7. Defect Management Procedures

### 7.1 Defect Lifecycle on the Project Board

Defects move through the same workflow as all other work:

```
To Do -> In Progress -> Code Review -> Testing -> Done
              ^                           |
              +------- retest fails ------+
```

If a fix fails verification in **Testing**, the defect is returned to **In Progress**, a comment records why, and the `reopened` label is added. This is counted in the Defect Reopen Rate.

Additional end states: **Rejected** (not a defect) and **Deferred** (accepted but postponed with justification). Both are recorded by a comment and a label, and the issue is closed.

### 7.2 Logging a Defect

Each defect is a GitHub Issue with Issue Type `bug` and must contain:

1. Defect title
2. Description of the problem
3. Steps to reproduce
4. Expected result
5. Actual (or simulated) result
6. Severity
7. Priority
8. Assigned team member
9. Current status (board Status field)
10. Related user story or test case (for example, `Relates to #12`)

Module and evidence (screenshot, log, or request/response) are added where available.

### 7.3 Severity Levels

Severity describes the **technical impact** of the defect.

| Severity | Definition | Example |
|---|---|---|
| Critical | Security breach, data loss or corruption, or system unusable | An unauthorised user can edit a conference |
| Major | A main function fails or violates an acceptance criterion, with no reasonable workaround | Duplicate conference codes are accepted |
| Minor | Cosmetic issue, unclear message, or a function that partly fails with an easy workaround | Typo in a confirmation message |

### 7.4 Priority Levels

Priority describes **how soon** the defect should be fixed. It is set separately from severity.

| Priority | Meaning |
|---|---|
| High | Fix first; blocks testing or release |
| Medium | Fix within the current cycle |
| Low | Fix if time permits |

### 7.5 Triage

The Project Manager reviews new defects, confirms severity, sets priority, and assigns an owner. Security defects and defects that violate acceptance criteria are prioritised first. A Critical defect is normally High priority.

### 7.6 Fix, Retest, and Closure

1. The developer fixes the defect on a branch and opens a pull request that references the defect issue.
2. A reviewer other than the author approves the pull request (**Code Review**).
3. The tester retests the fix and runs related regression tests (**Testing**).
4. If the retest passes, the defect moves to **Done** and the issue is closed with a comment. If it fails, it returns to **In Progress** with the `reopened` label.

For simulated defects, the workflow and resolution are demonstrations and not actual code fixes.

---

## 8. Quality Monitoring and Reporting Procedures

### 8.1 GitHub Project Workflow

The project uses a custom **Status** field with the following stages.

| Stage | Purpose | Contribution to Quality |
|---|---|---|
| To Do | Work is accepted, scoped, assigned, and has reviewed acceptance criteria | Prevents unclear or unowned work from starting |
| In Progress | Work is under way | Shows who is working on what and highlights bottlenecks |
| Code Review | A peer reviews the change against the checklist in Section 4.1 | Finds defects early, before testing |
| Testing | The tester verifies the work against test cases and acceptance criteria | Confirms requirements are met; failed items return to In Progress |
| Done | Work is verified and complete | Only verified work is counted as complete |

### 8.2 Quality Tracking: Fields and Labels

| Field | Values | How It Supports Quality Management |
|---|---|---|
| Issue Type | User Story, QA Task, Test Case, Bug | Separates requirements, QA activities, tests, and defects so each can be counted and charted |
| Severity | Critical, Major, Minor | Measures the impact of a defect and supports prioritisation |
| Priority | High, Medium, Low | Controls the order of work so the most important items are handled first |
| Test Status | Pass, Fail, Not Tested | Shows test progress and pass rate |
| Status | To Do, In Progress, Code Review, Testing, Done | Shows workflow progress and unresolved work |

Additional labels:

| Type | Labels |
|---|---|
| Module | `module:user-mgmt`, `module:conference-mgmt`, `module:registration` |
| Quality attribute | `quality:security`, `quality:reliability`, `quality:usability` |
| Defect tracking | `reopened`, `simulated` |

The labels and fields above are created in the repository and the GitHub Project. Where a field is implemented as a label (for example, severity), the label names are `severity:critical`, `severity:major`, and `severity:minor`.

### 8.3 Quality Metrics

| Metric | Formula | Target |
|---|---|---|
| Defect-to-Story Ratio | Total defects / total user stories | Monitor trend |
| Defect Closure Rate | Closed defects / total reported defects x 100 | Open Critical and Major defects = 0 |
| Defect Reopen Rate | Reopened defects / closed defects x 100 | Low and decreasing |
| Access-control test pass rate | Passed access-control tests / total access-control tests x 100 | 100% |
| Valid transaction success rate | Successful valid transactions / total valid transactions x 100 | At least 99% |
| Data-loss incidents | Count of incidents | 0 |
| Usability task completion rate | Users completing tasks unassisted / total users x 100 | At least 90% |
| Average usability rating | Mean user rating (1 to 5) | At least 4 |
| Requirements verified | User stories with all acceptance criteria verified / total stories x 100 | 100% by submission |
| Test execution progress | Executed test cases / planned test cases x 100 | 100% by submission |
| QA task completion | QA tasks in Done / total QA tasks x 100 | 100% by submission |

The Defect-to-Story Ratio is a ratio of defects to user stories. It is not traditional defect density measured per unit of software size.

For the Reopen Rate, each reopened defect is counted once in the reporting period, and the denominator is the defects that reached the closed state in that period.

Metrics that depend on real execution (transaction success rate, data-loss incidents, usability scores) can only be reported once actual tests are run. Until then they are reported as "not measured".

### 8.4 Monitoring Activities

- The board is reviewed at each team meeting for blocked, overdue, or unassigned items.
- Metrics are updated after each test cycle.
- Trends (for example, rising defect counts in one module) trigger a focused review of that module.
- GitHub Projects Insights charts (Issues by Status, Type, Priority, Assignee) are reviewed to monitor progress.

### 8.5 Reporting

| Report | Frequency | Prepared By | Contents |
|---|---|---|---|
| Weekly quality status report | Weekly | Khai (reviewed by Najman) | Task progress, tests run and passed, open defects by severity, metric values, risks |
| Defect summary | After each test cycle | Najman | New, fixed, reopened, and open defects by module |
| Final quality report | At submission | Najman (Project Manager) | Final metrics against targets, outstanding issues, lessons learned |

### 8.6 Escalation

If a Critical defect remains open, or a metric target is at risk, the Project Manager raises it at the next meeting and agrees on corrective action, owner, and deadline.
