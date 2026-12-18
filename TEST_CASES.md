# PART B – TASK B3: DEVELOP TEST CASES

## Conference Management System (CMS)

## 1. Introduction

This document contains the test cases developed for the Conference Management System (CMS). The purpose of these test cases is to verify that the selected system modules meet their specified functional and software quality requirements.

The test cases are based on the six user stories documented in the Software Quality Assurance (SQA) Plan (`SQA_PLAN.md`).

The selected modules are:

1. User Management
2. Conference Management
3. Conference Registration

### Important: Simulated Results

The CMS is a proposed system and has not been implemented. **No test in this document has been executed against a working CMS.**

- Results marked **Pass (Simulated)** show the expected behaviour of the system. They are simulated scenarios and are not actual test execution.
- Test cases marked **Not Tested** have not been run or simulated yet. Their Actual Result will be completed when they are executed or simulated, and their status will be changed to Pass or Fail.

## 2. Testing Approach

The test cases cover positive and negative testing scenarios to evaluate the system's functionality, security, reliability, and data validation.

- **Positive Testing:** Verify that the system accepts valid inputs and processes requests correctly (TC-01 to TC-06).
- **Negative Testing:** Verify that the system rejects invalid inputs and unauthorised requests (TC-02, TC-06 to TC-10).
- **Validation Testing:** Verify that required fields and input formats are properly checked (TC-01, TC-03, TC-07).
- **Security Testing:** Verify that only authorised users can access restricted functions (TC-02, TC-09).
- **Data Integrity Testing:** Verify that information is stored and maintained correctly (TC-04, TC-05).
- **Duplicate Testing:** Verify that duplicate accounts, conferences, and registrations are prevented (TC-06, TC-07, TC-08).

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
- The user is directed to the functions allowed by their role.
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

### TC-07: Reject Invalid and Duplicate Registration Data (Negative)

| Field | Description |
|---|---|
| Test Case ID | TC-07 |
| Related User Story | US-01: User Registration |
| Module | User Management |
| Test Objective | Verify that the system rejects registration with missing required fields, an invalid email format, or an email address that is already registered. |
| Preconditions | A user account with the email `existing.user@example.com` already exists. The registration service is available. |

**Test Steps:**

1. Open the user registration page.
2. Leave a required field (for example, full name) empty and click Register.
3. Enter an invalid email format (for example, `user@`) with all other fields valid and click Register.
4. Enter the already registered email `existing.user@example.com` with all other fields valid and click Register.
5. Check the system response for each attempt.

**Expected Result:**

- The missing required field is rejected with a message that identifies the field.
- The invalid email format is rejected with a clear message.
- The duplicate email address is rejected.
- No new user account is created in any of the three attempts.
- Error messages do not expose sensitive information.

| Field | Description |
|---|---|
| Actual Result | Not yet executed. |
| Test Status | Not Tested |

### TC-08: Reject Duplicate Conference Code (Negative)

| Field | Description |
|---|---|
| Test Case ID | TC-08 |
| Related User Story | US-03: Conference Creation |
| Module | Conference Management |
| Test Objective | Verify that the system prevents an organiser from creating a conference with a conference code that already exists. |
| Preconditions | The user is logged in with an organiser role. A conference with code `CONF-2027` already exists. |

**Test Steps:**

1. Log in using an organiser account.
2. Navigate to the Create Conference option.
3. Enter a valid title, date, venue, and description.
4. Enter the existing conference code `CONF-2027`.
5. Click the Submit button.
6. Check the system response and the conference listing.

**Expected Result:**

- The system rejects the duplicate conference code.
- A clear message explains that the code is already in use.
- No new conference record is created.
- The existing conference is not changed.

| Field | Description |
|---|---|
| Actual Result | Not yet executed. |
| Test Status | Not Tested |

### TC-09: Unauthorised User Cannot Update Conference (Security)

| Field | Description |
|---|---|
| Test Case ID | TC-09 |
| Related User Story | US-04: Update Conference Information |
| Module | Conference Management |
| Test Objective | Verify that a user without the organiser role cannot modify conference information, either through the interface or by calling the API directly. |
| Preconditions | A conference record exists. A participant account (non-organiser) is available. |

**Test Steps:**

1. Log in using a participant account.
2. Check whether the Edit Conference option is available for the conference.
3. Send an update request for the conference directly to the Conference Management API using the participant's session.
4. Send the same update request without any login session.
5. Reopen the conference details and compare them with the original data.

**Expected Result:**

- The Edit Conference option is not available to the participant.
- The direct API request from the participant is rejected as forbidden.
- The request without a login session is rejected as unauthenticated.
- The conference information is unchanged.

| Field | Description |
|---|---|
| Actual Result | Not yet executed. |
| Test Status | Not Tested |

### TC-10: Reject Registration for Closed or Non-Existent Conference (Negative)

| Field | Description |
|---|---|
| Test Case ID | TC-10 |
| Related User Story | US-05: Register for Conference |
| Module | Conference Registration |
| Test Objective | Verify that the system does not allow registration for a conference that is closed or does not exist. |
| Preconditions | The participant is logged in. A conference with registration closed exists. |

**Test Steps:**

1. Log in using a participant account.
2. Select the conference with registration closed and attempt to register.
3. Send a registration request for a conference ID that does not exist.
4. Check the system response and the participant's registration records.

**Expected Result:**

- The closed conference registration is rejected with a clear message.
- The request for a non-existent conference is rejected.
- No registration record is created in either case.

| Field | Description |
|---|---|
| Actual Result | Not yet executed. |
| Test Status | Not Tested |

## 4. Test Case Summary

| Test Case ID | User Story | Module | Testing Focus | Type | Status |
|---|---|---|---|---|---|
| TC-01 | US-01 | User Management | Account registration | Positive | Pass (Simulated) |
| TC-02 | US-02 | User Management | Authentication and security | Positive and negative | Pass (Simulated) |
| TC-03 | US-03 | Conference Management | Conference creation | Positive | Pass (Simulated) |
| TC-04 | US-04 | Conference Management | Conference information updates | Positive | Pass (Simulated) |
| TC-05 | US-05 | Conference Registration | Participant registration | Positive | Pass (Simulated) |
| TC-06 | US-06 | Conference Registration | Duplicate prevention | Negative | Pass (Simulated) |
| TC-07 | US-01 | User Management | Validation and duplicate email | Negative | Not Tested |
| TC-08 | US-03 | Conference Management | Duplicate conference code | Negative | Not Tested |
| TC-09 | US-04 | Conference Management | Access control on update | Security | Not Tested |
| TC-10 | US-05 | Conference Registration | Closed or non-existent conference | Negative | Not Tested |

Status counts: 6 Pass (Simulated), 0 Fail, 4 Not Tested.

## 5. Test Coverage

The ten test cases cover all six user stories. Every user story has at least one test case.

| User Story | Test Cases |
|---|---|
| US-01 | TC-01, TC-07 |
| US-02 | TC-02 |
| US-03 | TC-03, TC-08 |
| US-04 | TC-04, TC-09 |
| US-05 | TC-05, TC-10 |
| US-06 | TC-06 |

| Quality Attribute | Related Test Cases |
|---|---|
| Security | TC-02, TC-09 |
| Reliability | TC-01, TC-03, TC-04, TC-05, TC-06, TC-07, TC-08, TC-10 |
| Usability | TC-01, TC-02, TC-05, TC-06, TC-07 |

Coverage gaps: US-02 has a single combined test case. Further cases for wrong-role access and access to protected functions without login can be added during test execution.

## 6. Conclusion

The ten test cases provide a structured approach to evaluating the functional and quality requirements of the Conference Management System. Each test case is linked to a user story so that testing is based on defined requirements.

Six test cases have simulated results that show expected behaviour. Four test cases have not been tested. When the CMS or a prototype exists, all test cases should be executed, and any Fail results should be logged as defects in GitHub Issues and linked back to the relevant test case.
