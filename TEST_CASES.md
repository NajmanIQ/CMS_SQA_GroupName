
# PART B – TASK B3: DEVELOP TEST CASES

## Conference Management System (CMS)

## 1. Introduction

This document contains the test cases developed for the Conference Management System (CMS). The purpose of these test cases is to verify that the selected system modules meet their specified functional and software quality requirements.

The test cases are based on the six user stories documented in the Software Quality Assurance (SQA) Plan.

The selected modules are:

1. User Management
2. Conference Management
3. Conference Registration

Since the CMS is a proposed system and has not been fully implemented, the test results in this document use simulated testing scenarios. These results demonstrate the expected system behaviour and do not represent actual execution against a working CMS.

## 2. Testing Approach

The test cases cover positive and negative testing scenarios to evaluate the system's functionality, security, reliability, and data validation.

The following testing techniques are applied:

- **Positive Testing:** Verify that the system accepts valid inputs and processes requests correctly.
- **Negative Testing:** Verify that the system rejects invalid inputs and unauthorised requests.
- **Validation Testing:** Verify that required fields and input formats are properly checked.
- **Security Testing:** Verify that only authorised users can access restricted functions.
- **Data Integrity Testing:** Verify that information is stored and maintained correctly.
- **Duplicate Testing:** Verify that duplicate accounts, conferences, and registrations are prevented.

## 3. Test Cases

### TC-01: User Account Registration

| Field | Description |
|---|---|
| Test Case ID | TC-01 |
| Related User Story | US-01: User Registration |
| Module | User Management |
| Test Objective | Verify that a new user can successfully register an account using valid information. |
| Preconditions | The user is not currently registered in the CMS. The registration service is available. |

**Test Steps:**

1. Open the user registration page.
2. Enter a valid full name.
3. Enter a valid email address.
4. Enter a valid password.
5. Complete all other required fields.
6. Click the Register button.
7. Check the system response.

**Expected Result:**

- The system validates all required fields.
- The system accepts the valid registration information.
- A new user account is created successfully.
- A registration confirmation message is displayed.

| Field | Description |
|---|---|
| Actual Result | Simulated: The system accepts the valid information and displays a successful registration confirmation. |
| Test Status | Pass (Simulated) |

### TC-02: User Login and Authentication

| Field | Description |
|---|---|
| Test Case ID | TC-02 |
| Related User Story | US-02: Secure User Login |
| Module | User Management |
| Test Objective | Verify that registered users can log in using valid credentials and unauthorised login attempts are rejected. |
| Preconditions | A registered user account exists in the system. The authentication service is available. |

**Test Steps:**

1. Open the CMS login page.
2. Enter a registered email address.
3. Enter the correct password.
4. Click the Login button.
5. Verify that the user is successfully authenticated.
6. Log out of the system.
7. Attempt to log in again using an incorrect password.
8. Check the system response.

**Expected Result:**

- The system authenticates users with valid credentials.
- The user is redirected to the appropriate dashboard based on their role.
- The system rejects incorrect credentials.
- An appropriate error message is displayed without exposing sensitive information.

| Field | Description |
|---|---|
| Actual Result | Simulated: Valid credentials allow access to the CMS, while incorrect credentials are rejected with an appropriate error message. |
| Test Status | Pass (Simulated) |

### TC-03: Create Conference

| Field | Description |
|---|---|
| Test Case ID | TC-03 |
| Related User Story | US-03: Conference Creation |
| Module | Conference Management |
| Test Objective | Verify that an authorised conference organiser can create a new conference using valid information. |
| Preconditions | The user is logged in with an organiser role. The conference management service is available. |

**Test Steps:**

1. Log in using an organiser account.
2. Navigate to the Conference Management section.
3. Select the Create Conference option.
4. Enter a valid conference title.
5. Enter a unique conference code.
6. Enter the conference date, venue, and description.
7. Click the Submit button.
8. Check the system response and conference listing.

**Expected Result:**

- The system validates all required conference information.
- The system accepts the unique conference code.
- A new conference record is created successfully.
- The conference information is displayed in the conference listing.
- A successful creation message is displayed.

| Field | Description |
|---|---|
| Actual Result | Simulated: The system accepts the valid conference information and displays the newly created conference in the listing. |
| Test Status | Pass (Simulated) |

### TC-04: Update Conference Information

| Field | Description |
|---|---|
| Test Case ID | TC-04 |
| Related User Story | US-04: Update Conference Information |
| Module | Conference Management |
| Test Objective | Verify that an authorised organiser can update existing conference information correctly. |
| Preconditions | An existing conference record is available. The user is logged in with an organiser role. |

**Test Steps:**

1. Log in using an organiser account.
2. Navigate to the Conference Management section.
3. Select an existing conference.
4. Click the Edit Conference option.
5. Change the conference description and venue.
6. Click the Save Changes button.
7. Reopen the conference details.
8. Verify the updated information.

**Expected Result:**

- The system accepts valid changes.
- The updated conference information is saved correctly.
- The new information is displayed when the conference details are reopened.
- A successful update confirmation message is displayed.
- Unauthorised users cannot modify conference information.

| Field | Description |
|---|---|
| Actual Result | Simulated: The system saves the updated conference information and displays the latest details when the record is reopened. |
| Test Status | Pass (Simulated) |

### TC-05: Participant Conference Registration

| Field | Description |
|---|---|
| Test Case ID | TC-05 |
| Related User Story | US-05: Register for Conference |
| Module | Conference Registration |
| Test Objective | Verify that an authenticated participant can successfully register for an available conference. |
| Preconditions | The participant has a registered CMS account. An available conference exists. The participant has not registered for that conference. |

**Test Steps:**

1. Log in using a participant account.
2. Navigate to the available conferences page.
3. Select a conference that is open for registration.
4. View the conference details.
5. Click the Register button.
6. Confirm the registration.
7. Check the registration status.

**Expected Result:**

- The system verifies that the participant is authenticated.
- The system checks that the selected conference is available for registration.
- A registration record is created and linked to the correct participant and conference.
- A successful registration confirmation message is displayed.

| Field | Description |
|---|---|
| Actual Result | Simulated: The system accepts the participant's registration and displays a successful registration confirmation. |
| Test Status | Pass (Simulated) |

### TC-06: Prevent Duplicate Conference Registration

| Field | Description |
|---|---|
| Test Case ID | TC-06 |
| Related User Story | US-06: Prevent Duplicate Registrations |
| Module | Conference Registration |
| Test Objective | Verify that the system prevents the same participant from registering for the same conference more than once. |
| Preconditions | The participant has a registered account and has already successfully registered for an available conference. |

**Test Steps:**

1. Log in using the participant account.
2. Navigate to the conference registration page.
3. Select the conference for which the participant has already registered.
4. Attempt to register for the same conference again.
5. Click the Confirm Registration button if available.
6. Check the system response.
7. Verify the participant's registration records.

**Expected Result:**

- The system detects that the participant already has an active registration for the selected conference.
- The system rejects the duplicate registration or returns the existing registration through an idempotent response.
- No additional active registration record is created.
- An appropriate message informs the participant that they are already registered.

| Field | Description |
|---|---|
| Actual Result | Simulated: The system detects the existing registration and prevents a second active registration record from being created. |
| Test Status | Pass (Simulated) |

## 4. Test Case Summary

The following table summarises the six test cases developed for the CMS.

| Test Case ID | User Story | Module | Testing Focus | Simulated Status |
|---|---|---|---|---|
| TC-01 | US-01 | User Management | Account registration | Pass |
| TC-02 | US-02 | User Management | Authentication and security | Pass |
| TC-03 | US-03 | Conference Management | Conference creation | Pass |
| TC-04 | US-04 | Conference Management | Conference information updates | Pass |
| TC-05 | US-05 | Conference Registration | Participant registration | Pass |
| TC-06 | US-06 | Conference Registration | Duplicate prevention | Pass |

## 5. Test Coverage

The six test cases cover all six user stories identified in the SQA Plan.

| Quality Attribute | Related Test Cases |
|---|---|
| Security | TC-02, TC-04, TC-05 |
| Reliability | TC-01, TC-03, TC-04, TC-05, TC-06 |
| Usability | TC-01, TC-02, TC-05, TC-06 |

The test cases also evaluate input validation, authentication, authorisation, data integrity, and duplicate prevention.

## 6. Conclusion

The six test cases provide a structured approach to evaluating the functional and quality requirements of the Conference Management System.

Each test case is linked to a corresponding user story to ensure that the testing activities are based on defined system requirements.

The simulated testing scenarios demonstrate how the CMS is expected to behave under valid and invalid conditions. They also provide a foundation for future test execution when the system is implemented.

Overall, these test cases support Software Quality Assurance by helping the project team identify potential defects, verify system requirements, and evaluate whether the proposed CMS meets its defined software quality objectives.
