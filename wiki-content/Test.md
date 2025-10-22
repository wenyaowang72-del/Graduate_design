# Test for DEG

This page provides comprehensive testing documentation for the Dutch-Election-Game-Simulation project, including testing results, test plans, and acceptance test reports.

---

## 📋 Table of Contents

- [🔍 Backend Test Report](#-backend-test-report)
- [🧩 Integration Test Report](#integration-test-report-backend-test-report)
- [📋 Unit Test Plan](#-unit-test-plan)
- [🎲 Acceptance Test Report: Choose Role Page](#-acceptance-test-report-choose-role-page-functionality)
- [🧑‍🏫 Acceptance Test Report: Facilitator Page Functionality](#-acceptance-test-report-facilitator-page-functionality)
- [🏠 Acceptance Test Report: Create Room Page](#-acceptance-test-report-create-room-page-functionality)
- [🚪 Acceptance Test Report: Enter Page](#-acceptance-test-report-enter-page-functionality)
- [🎯 Acceptance Test Report: Set Objectives Page](#-acceptance-test-report-set-objectives-page-functionality)
- [🏅 Acceptance Test Report: Voting Page](#-acceptance-test-report-voting-page-functionality)
- [🏆 Acceptance Test Report: Election Result Page](#-acceptance-test-report-election-result-page-functionality)
- [📚 Acceptance Test Report: Tutor Finish Vote Page](#-acceptance-test-report-tutor-finish-vote-page-functionality)

- [📅 Test in April 2025](#-test-in-april-2025)

---

## 🔍 Backend Test Report

### 1. ChooseObjectivesTest

**Test Objective**

To verify the `RoomController`'s objective-setting functionality, covering the following scenarios:

1. Successfully setting objectives.
2. Setting objectives when the room does not exist.
3. Setting objectives when the role does not exist.

**Test Results**

All tests passed, confirming that objectives were correctly set and expected status codes and messages were returned.

1.  **testChooseObjective**: **Passed** - Verified successful objective setting for an existing room and role. Objectives were set correctly, and the response was as expected.
2.  **testChooseObjectivesWithNonExistingRoom**: **Passed** - Correctly handled the case of setting objectives in a non-existent room, returning the expected "404 Not Found" response.
3.  **testChooseObjectivesWithNonExistingRole**: **Passed** - Correctly handled the case of setting objectives for a non-existent role, returning the expected "404 Not Found" response.

**Screenshot**

![](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/test/backend/result/ChooseObjectivesTest.png)

### 2. CreateRoomTest

**Test Objective**
To verify the `RoomController`'s room creation functionality, covering the following scenarios:

1. Creating a room successfully with valid data.
2. Attempting to create a room with invalid data.

**Test Results**

1. **testCreateRoomSuccessfully**: **Passed** - Room creation was successful with valid data. A new room was created, and the system returned a `201 CREATED` response as expected.
2. **testCreateRoomWithInvalidData**: **Failed** - This test expected a `RuntimeException` due to invalid data, but no exception was thrown, and the test did not produce the anticipated response.

**Possible Cause for Failure**

- The backend does not check if the `roomId` or other required fields are `null`, which can lead to unexpected behavior when invalid data is provided.

**Screenshot**
![](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/test/backend/result/CreatRoomTest.png)

### 3. GameContextManagerTest

**Test Objective**
To verify `GameContextManager`'s game management functionality, covering:

1. Adding, retrieving, and removing game instances.
2. Handling both existing and non-existent room IDs correctly.

**Test Results**
All tests passed, confirming expected behavior for game instance management.

1.  **testAddGame**: **Passed** - Successfully added a new game instance and confirmed its presence in the `games` map.
2.  **testAddExistingGame**: **Passed** - Successfully replaced an existing game instance with a new one for the same room ID, confirming that the existing instance was updated correctly.
3.  **testRetrieveGame**: **Passed** - Successfully retrieved an existing game instance by room ID, confirming expected retrieval functionality.
4.  **testRetrieveNonExistingGame**: **Passed** - Correctly returned `null` when attempting to retrieve a non-existent game.
5.  **testRemoveGame**: **Passed** - Successfully removed an existing game instance, verifying that subsequent retrieval attempts return `null`.
6.  **testRemoveNonExistingGame**: **Passed** - Correctly handled attempts to remove a non-existent game without throwing exceptions, maintaining the stability of the `games` map.

**Screenshot**

![](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/test/backend/result/GameContextManagerTest.png)

### 4. JoinRoomTest

**Test Objective**
To verify `RoomController`'s functionality for players joining a room and selecting roles, covering:

1. Successfully joining a room.
2. Handling invalid room IDs or player names when joining.
3. Successful and unsuccessful role selection.
4. Concurrent room join and role selection scenarios.

**Test Results**

1. **testJoinRoomSuccessfully**: **Partially Passed** - The join action was successful; however, the backend only replied to the sender and did not broadcast the join event to other players in the room. This behavior does not fully meet the requirements, as all players in the room should be notified of a new join event.
2. **testJoinRoomWithWrongRoomId**: **Failed** - When attempting to join a room with an invalid room ID, the backend did not return the expected "404 Not Found" response, leading to a failure.
3. **testJoinRoomWithExistingPlayerName**: **Passed** - Successfully detected a name conflict when attempting to join with a player name that already exists in the room, returning the expected "400 Bad Request" response.
4. **testChooseRoleSuccessfully**: **Passed** - Successfully assigned a role to a player in an existing room, returning the expected success response and notifying other players.
5. **testChooseRoleWithWrongRoomId**: **Failed** - When attempting to choose a role in a non-existent room, the backend did not return the expected "404 Not Found" response.
6. **testChooseRoleWithoutPlayerName**: **Passed** - Correctly identified the missing player name as invalid input, returning a "400 Bad Request" response as expected.
7. **testChooseRoleWithoutRoleName**: **Failed** - When the `roleName` was missing, the backend did not check for this condition, leading to an error without returning a "400 Bad Request" response.
8. **testConcurrentJoinRoom**: **Passed** - Successfully handled multiple concurrent join requests, ensuring that all players were added without conflicts.
9. **testConcurrentChooseRole**: **Passed** - Successfully handled concurrent role selection requests, ensuring correct role assignment without conflicts.

**Possible Causes for Failures and Issues**

1.  In **testJoinRoomSuccessfully**, the backend only replied to the sender and did not broadcast to other players in the room.
2.  In **testJoinRoomWithWrongRoomId** and **testChooseRoleWithWrongRoomId**, the backend did not handle non-existent room IDs properly, failing to return the expected "404 Not Found" responses.
3.  In **testChooseRoleWithoutRoleName**, the backend did not validate the presence of `roleName`, resulting in an error rather than a proper "400 Bad Request" response.

**Screenshot**

![](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/test/backend/result/JoinRoomTest.png)

### 5. RoleHolderTest

**Test Objective**
To verify `RoleHolder`'s role management functionality, covering role addition, retrieval, removal, and existence checks, with the following scenarios:

1.  Initializing the default role collection.
2.  Adding, deleting, and retrieving roles successfully.
3.  Checking the existence of a role.

**Test Results**
All tests in this suite passed, confirming that `RoleHolder` is functioning as expected.

**Test Cases**

1.  **testInitialiseRoleHolderWithDefaultRole**: **Passed** - Verified that the default roles are initialized correctly in the `roleMap`, matching the expected role collection.
2.  **testAddNewRole**: **Passed** - Successfully added a new role to the `roleMap` and verified its presence.
3.  **testAddRoleWithExistingRoleName**: **Passed** - Successfully replaced an existing role in the `roleMap` when a new role with the same name was added, confirming expected overwrite functionality.
4.  **testRetrieveRole**: **Passed** - Successfully retrieved an existing role by name, confirming expected retrieval functionality.
5.  **testRetrieveANonExistentRole**: **Passed** - Correctly returned `null` when attempting to retrieve a non-existent role.
6.  **testRemoveRole**: **Passed** - Successfully removed an existing role from the `roleMap`, ensuring it was no longer retrievable.
7.  **testRemoveNonExistingRole**: **Passed** - Correctly handled attempts to remove a non-existent role without throwing exceptions, maintaining the stability of the `roleMap`.
8.  **testCheckExistenceOfRole**: **Passed** - Correctly returned `true` for an existing role and `false` for a non-existent role, confirming accurate existence-check logic.

**Screenshot**

![](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/test/backend/result/RoleHolderTest.png)

---

## 🧩 Integration Test Report

**Date**: May 6, 2025  

**Tester**: Wenyao Wang, Yuxin Huang, Tongjia Hu, Yingyi Luan

**Report Author**: Wenyao Wang 

**Environment**: Production-like deployment

### 1. Overview

This integration test covered core workflows including login/logout broadcasting, room management, role interactions, round control and transitions, reaction limits, and voting flow.


### 2. Issues Discovered

| #  | Description                                                                 | Expected Behavior                                                      | Actual Behavior                                               | Assigned To                     | Status    |
|----|-----------------------------------------------------------------------------|------------------------------------------------------------------------|---------------------------------------------------------------|---------------------------------|-----------|
| 1  | Logout action does not trigger a broadcast                                   | Logout should notify all users in the room                              | No broadcast sent                                            | Yuchen Dong                     | Fixed ✅     |
| 2  | Logout not sitck in the top                       | Logout fixed at top of page                            | Message scrolls away with page                               | Yuchen Dong                     | Fixed ✅     |
| 3  | Entering a duplicate username in the same room creates a new room instead of an error | Duplicate username should be rejected with “name already exists”        | New room is created without error                            | —                               | Fixed ✅      |
| 4  | Students cannot access via Share Link after deployment                       | Share Link should allow students to join the specified room             | Link does nothing or shows a blank page                      | —                               | Fixed ✅      |
| 5  | Facilitator cannot see when students complete Objectives                     | Completed flag should appear next to each student’s name                | No indicator of completion                                   | Xinyi Yuan                      | Fixed ✅      |
| 6  | Students can add unlimited “frowning/smiling” reactions to other roles       | "frowning/smiling" can only be added by facilutator                          | Infinite reactions can be added                              | Wenquan Wang                    | Fixed ✅      |
| 7  | Pros/Cons panel for facilitator overlaps chat when list grows too long       | Panel should scroll internally or resize to keep chat visible           | Panel expands over chat area                                 | Jiayuan Li                      | Fixed ✅     |
| 8  | No success/failure feedback shown after rolling dice                          | UI should display a clear “Success” or “Failure” message after roll     | No feedback displayed                                        | Yuchen Dong                     |Fixed ✅      |
| 9  | Facilitator cannot remove users in the waiting room                          | Facilitator should have a remove button in waiting room list           | Remove option is unavailable                                 | Xinyi Yuan                      | Fixed ✅      |
| 10 | Round number displays as negative value in game settings                      | Round count should always be a positive integer                         | Negative number shown                                        | Yuchen Dong                     | Fixed ✅     |
| 11 | Students can roll dice at any time after adding Action and Argument         | Dice roll should after facilitator choose the valid action          | Dice roll remains enabled at all times                       | Yuchen Dong                     | Fixed ✅      |
| 12 | Next round’s Action and Argument fields retain previous round’s input       | Fields should reset at the start of each round                          | Previous inputs persist                                      | Xinyi Yuan                      | Fixed ✅   |
| 13 | After round ends, the UI does not navigate to the Vote page                 | UI should automatically transition to the Vote page when a round ends   | Stays on round results screen                                | Wenquan Wang / Jiayuan Li / Sixuan Chen | Open      |


### 3. Follow-up Plan

1. **Prioritization**  
   - **P0** (Critical): #1, #4, #5, #8, #13  
   - **P1** (High): #2, #3, #6, #7, #9, #10, #11  
   - **P2** (Medium): #12 (already fixed)

2. **Fix Assignment**  
   Team members should address their assigned issues according to priority and submit pull requests as soon as possible.

3. **Regression Testing**  
   Once fixes are merged, conduct a full end-to-end regression test, with special attention to broadcasting, page transitions, and link access.


**Tester**: Wenyao Wang, Yuxin Huang, Tongjia Hu, Yingyi Luan
  
**Date**: May 6, 2025

---



## Integration Test Report 2

**Date**: May 7, 2025  

**Tester**: All team  

**Report Author**: Wenyao Wang 

**Environment**: Production-like deployment

---

### 1. Overview

This second integration test focused on facilitator controls, voting permissions, UI stability during voting and avatar interactions, object-selection confirmation flows, and vote-state resets across rounds.

---

### 2. Issues Discovered

| #  | Description                                                                                           | Expected Behavior                                                                                   | Actual Behavior                                                      | Assigned To                      | Status |
|----|-------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|----------------------------------------------------------------------|----------------------------------|--------|
| 1  | Teacher-side control over dice rolling                                                                | Facilitator should be able to enable/disable students’ ability to roll dice                         | No control present; dice roll always available                       | Yuchen                            | Fixed ✅  |
| 2  | Voting phase allows everyone to vote, not just the team leader                                        | Only the team leader may cast a vote                                                                | All participants can vote                                             | Sixuan, Jiayuan, Wenquan          | Fixed ✅  |
| 3  | “Continue” button remains after voting and, when clicked, renders the screen black                   | After voting, "Continue" button should go back to "Home" or deleted                            | Screen goes black on Continue click                                   | Sixuan, Jiayuan, Wenquan          | Fixed ✅   |
| 4  | Continuously clicking avatar flip (cry/smile reactions) causes the right border to shift continuously | Avatar flip should not alter layout or cause any UI element to move unexpectedly                   | Right border shifts with each click                                   | Yuchen, Wenquan                   | Fixed ✅  |
| 5  | Object-selection phase: confirm button only applies to newly added objectives, not existing selections | Confirm should apply to all selected objectives or clearly indicate which items are pending confirm | Existing selections lack a confirm option, causing ambiguity          | Xinyi                             | Fixed ✅  |
| 6  | On teacher side, during a second voting round, player vote statuses are not reset                      | Each new voting round should reset all players’ vote status                                         | Previous vote statuses persist into the second round, blocking new votes | Sixuan, Jiayuan, Wenquan          | Fixed ✅  |

---

### 3. Follow-up Plan

1. **Priority**  
   - **P0 (Critical)**: #2, #3, #6  
   - **P1 (High)**: #1, #5  
   - **P2 (Medium)**: #4

2. **Next Steps**  
   - Developers to address assigned issues according to priority.  
   - Once fixes are merged, perform a focused regression on voting flows, dice controls, and object-selection UI.

3. **Regression Testing**  
   - Verify facilitator’s dice-roll toggle.  
   - Confirm only team leader can vote and that vote-state resets properly.  
   - Ensure Continue transition works without blank screens.  
   - Validate UI layout stability during avatar interactions.  
   - Test confirm behavior across all selected objectives.



**Tester**: All team
**Date**: May 7, 2025  


---

## Integration Test Report 3

**Date**: May 13, 2025  
**Report Author**: Wenyao Wang  
**Environment**: Production-like deployment



### 1. Overview

This third integration test focused on dice-roll synchronization, facilitator controls, argument scoring, voting visibility and controls, and chat UI positioning.



### 2. Issues Discovered

| #  | Description                                                                                              | Expected Behavior                                                                                     | Actual Behavior                                                                                                 | Assigned To     | Status    |
|----|----------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------|-----------------|-----------|
| 1  | Dice spinner never stops: after clicking Roll then Next Turn, data sync arrives but result not displayed   | Upon advancing to the next turn, spinner should stop and show the dice result                         | Spinner continues indefinitely; result never appears                                                            | Xinyi           | Open      |
| 2  | Facilitator Remove User broken: requires logout & rename                                                 | Remove User should work immediately without logout or renaming                                        | Remove only succeeds after facilitator logs out and changes name                                                | Xinyi           | Open      |
| 3  | Dice roll not restricted: teams can roll without facilitator approval                                     | Dice button should be disabled until facilitator grants approval                                      | Teams can roll at any time                                                                                      | Xinyi           | Open      |
| 4  | Argument score adjust missing on student side                                                            | Students should be able to increment/decrement argument scores by one                                 | No UI controls for adjusting argument scores                                                                    | Jiayuan         | Open      |
| 5  | Team members cannot see leader’s voting results                                                          | All team members should see the team leader’s vote results                                            | Vote results only visible to the leader; team members see nothing                                                | Sixuan          | Open      |
| 6  | FinishVote button remains active with no feedback after click                                            | FinishVote should disable after one click and indicate transition to negotiation phase                | Button stays enabled; no UI feedback for entering negotiation                                                   | Sixuan          | Open      |
| 7  | Chat box selector scrolls off-screen                                                                     | Team-to-team selector in chat box should remain fixed at top-right, even when scrolling               | Selector scrolls out of view when the page is scrolled                                                          | Wenquan         | Fixed ✅  |
| 8  | Teacher-to-team private chat enabled (undesired)                                                         | Teacher private-to-team chat option should be disabled                                                 | Teacher can open private chat with any team                                                                      | Wenquan         | Fixed ✅  |



### 3. Follow-up Plan

1. **Priority**  
   - **P0 (Critical)**: #1, #3, #5, #6  
   - **P1 (High)**: #2, #4  
   - **P2 (Low)**: #7, #8 (already closed)

2. **Next Steps**  
   - Assigned developers implement fixes according to priority.  
   - After merges, execute targeted regression tests on dice-sync, facilitator controls, voting visibility, and chat UI.

3. **Regression Testing**  
   - Verify spinner stops and result displays when moving to next turn.  
   - Confirm Remove User works without logout/rename.  
   - Ensure dice roll respects facilitator approval.  
   - Validate argument score controls appear and operate correctly.  
   - Check that all team members can view leader’s vote results.  
   - Ensure FinishVote disables and shows negotiation feedback.  
   - Confirm chat selector remains fixed and teacher private chat is disabled.



**Tester**: All team 

**Date**: May 21, 2025  

---


## 📋 Unit Test Plan

### 1. Test Objectives

- Ensure the functionality of the `RoomController`, including room creation, player joining, role selection, and objective setting.
- Validate the role management functionalities in the `RoleHolder`, including role addition, removal, and retrieval.
- Verify the game logic in the `Game` class, including player management and room interactions.

### 2. Test Scope

- Include all public methods of the `RoomController`.
- Include role management methods in the `RoleHolder` class.
- Cover game state management and player management methods in the `Game` class.
- Exclude integration tests involving external dependencies (e.g., databases, external APIs).

### 3. Test Approach

- Utilize JUnit for unit testing, and Maven for dependencies.
- Employ boundary testing, exception testing, and functional testing methods.

### 4. Test Environment

- Java runtime environment with Spring Boot.
- JUnit 5 as the testing framework.
- Local development environment setup to ensure all dependencies are available.

### 5. Pass/Fail Criteria

- All functional test cases should pass, with no exceptions raised.
- Edge cases should conform to expected results.

### 6. Test Result Recording and Reporting

- Utilize JUnit's built-in reporting features to record test results.
- Test results will be automatically generated and stored in the CI/CD system after each build.

### 7. Test Cases

#### 7.1 GameContextManager Class

**Objective**

To verify that `GameContextManager` can correctly manage `Game` instances by adding, retrieving, and removing games based on room IDs.

**Test Cases**

1. **Add a Game Successfully**

   - **Action**: Add a valid `Game` instance with a unique `roomId`.
   - **Expected Result**: `Game` is added to `games` map, and can be retrieved by `roomId`.

2. **Add a Game with Existing `roomId`**

   - **Action**: Add another `Game` with the same `roomId` as an existing entry.
   - **Expected Result**: The existing `Game` instance is replaced by the new one in `games` map.

3. **Retrieve a Game Successfully**

   - **Action**: Retrieve a `Game` using an existing `roomId`.
   - **Expected Result**: The correct `Game` instance is returned.

4. **Retrieve a Non-Existent Game**

   - **Action**: Retrieve a `Game` using a `roomId` that doesn't exist in `games`.
   - **Expected Result**: `null` is returned, indicating no game found.

5. **Remove an Existing Game**

   - **Action**: Remove a `Game` using a valid `roomId`.
   - **Expected Result**: The `Game` is removed from `games`, and subsequent retrieval returns `null`.

6. **Remove a Non-Existent Game**
   - **Action**: Attempt to remove a `Game` using a `roomId` that doesn't exist in `games`.
   - **Expected Result**: No exception is thrown, and the map remains unchanged.

#### 7.2 `RoleHolder` Class

**Objective**

To confirm that `RoleHolder` can correctly add, retrieve, check, and remove `Role` instances.

**Test Cases**

1. **Initialize RoleHolder with Default Roles**

   - **Action**: Instantiate `RoleHolder` without any additional setup.
   - **Expected Result**: `roleMap` contains default roles defined in the constructor.

2. **Add a New Role Successfully**

   - **Action**: Add a new `Role` with a unique role name.
   - **Expected Result**: The role is added to `roleMap`, and can be retrieved by its name.

3. **Add a Role with Existing Name**

   - **Action**: Add a new `Role` with a name that already exists in `roleMap`.
   - **Expected Result**: The existing role is replaced by the new one in `roleMap`.

4. **Retrieve a Role Successfully**

   - **Action**: Retrieve a `Role` using an existing role name.
   - **Expected Result**: The correct `Role` instance is returned.

5. **Retrieve a Non-Existent Role**

   - **Action**: Retrieve a `Role` using a role name that doesn't exist in `roleMap`.
   - **Expected Result**: `null` is returned, indicating no role found.

6. **Remove an Existing Role**

   - **Action**: Remove a `Role` using a valid role name.
   - **Expected Result**: The `Role` is removed from `roleMap`, and subsequent retrieval returns `null`.

7. **Remove a Non-Existent Role**

   - **Action**: Attempt to remove a `Role` using a name that doesn't exist in `roleMap`.
   - **Expected Result**: No exception is thrown, and the map remains unchanged.

8. **Check Existence of a Role (Existing and Non-Existent)**
   - **Action**: Use `hasRole` to check for an existing role and a non-existent one.
   - **Expected Result**: `hasRole` returns `true` for existing roles and `false` for non-existent ones.

#### 7.3 `RoomController` Class

**Objective**

To test the `RoomController` class's methods for creating, joining, and managing rooms, including role assignment and setting objectives.

**Test Cases**

1. **Create Room Successfully**

   - **Action**: Call `createRoom` with a valid `GameSettingDto` and `reply-to` header.
   - **Expected Result**: A `Room` instance is created with a unique ID and facilitator, added to the game context manager. Success message with status code `201 CREATED` is sent to `reply-to`.

2. **Create Room with Invalid Data**

   - **Action**: Call `createRoom` with an invalid `GameSettingDto` (e.g., null or missing fields) and `reply-to` header.
   - **Expected Result**: A `RuntimeException` or `400 BAD REQUEST` error message is sent to `reply-to`, and no room is added to the game context.

3. **Join Room Successfully**

   - **Action**: Call `joinMessage` with a valid `JoinPlayerDto`, an existing room ID, and `reply-to` header.
   - **Expected Result**: The player is added to the room, a success message is sent to `reply-to` with status `200 OK`, and all players in the room receive a join notification.

4. **Join Room - Room Not Found**

   - **Action**: Call `joinMessage` with a valid `JoinPlayerDto` but with a non-existent room ID.
   - **Expected Result**: A `404 NOT FOUND` message is sent to `reply-to`, indicating the room does not exist. No players are added.

5. **Join Room - Player Name Already Exists**

   - **Action**: Call `joinMessage` with a `JoinPlayerDto` where the player's name already exists in the room.
   - **Expected Result**: A `400 BAD REQUEST` message is sent to `reply-to`, indicating a name conflict. No duplicate player is added.

6. **Choose Role Successfully**

   - **Action**: Call `chooseRole` with a valid `ChooseRoleDto`, an existing room ID, and `reply-to` header.
   - **Expected Result**: The player's role is successfully assigned, a success message is sent to `reply-to` with status `200 OK`, and all players are notified.

7. **Choose Role - Room Not Found**

   - **Action**: Call `chooseRole` with a `ChooseRoleDto` for a non-existent room ID.
   - **Expected Result**: A `404 NOT FOUND` message is sent to `reply-to`, indicating the room does not exist.

8. **Choose Role - Player or Role Not Found**

   - **Action**: Call `chooseRole` with a `ChooseRoleDto` where the player or role does not exist.
   - **Expected Result**: A `400 BAD REQUEST` message is sent to `reply-to`, indicating the player or role was not found.

9. **Set Objectives Successfully**

   - **Action**: Call `setObjectives` with a valid `Role` DTO (with objectives) and an existing room ID.
   - **Expected Result**: Objectives are assigned to the role, and a success message with status `200 OK` is sent to `reply-to`.

10. **Set Objectives - Room Not Found**

    - **Action**: Call `setObjectives` with a `Role` DTO for a non-existent room ID.
    - **Expected Result**: A `404 NOT FOUND` message is sent to `reply-to`, indicating the room does not exist.

11. **Set Objectives - Role Not Found**

    - **Action**: Call `setObjectives` with a `Role` DTO for a room where the specified role does not exist.
    - **Expected Result**: A `404 NOT FOUND` message is sent to `reply-to`, indicating the role was not found.

12. **Concurrent Room Creation**

    - **Action**: Use multiple threads to call `createRoom` with different `GameSettingDto` instances simultaneously.
    - **Expected Result**: Each thread successfully creates a unique room without conflicts, and each response confirms successful creation.

13. **Concurrent Join Room**

    - **Action**: Use multiple threads to call `joinMessage` for the same room with different player names.
    - **Expected Result**: Each player is added to the room without conflicts. All players in the room are notified of each new join action.

14. **Concurrent Role Assignment and Objective Setting**
    - **Action**: Multiple threads attempt to call `chooseRole` and `setObjectives` on the same room and role.
    - **Expected Result**: Each role is assigned only once per player, and objectives are set without overlap. All responses confirm successful actions without concurrency issues.

## 🏠 Acceptance Test Report: Create Room Page Functionality

### Test Scenarios and Results

| **Scenario**                                    | **Given**                                        | **When**                                                         | **Then**                                                                                           | **Result**                                                                                                                                                 | Last Test Date | Tester      |
| ----------------------------------------------- | ------------------------------------------------ | ---------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------- | ----------- |
| **Room Creation Page loads correctly**          | The teacher accesses the Room Creation page URL. | The page is loaded.                                              | The system should display the "Start Game" button and relevant instructions for room creation.     | **Pass**. The page loaded successfully with all necessary elements displayed.                                                                              | 2025-05-02     | Yuchen Dong |
| **Teacher creates a new room**                  | The teacher is on the Room Creation page.        | The teacher clicks the "Start Game" button.                      | The system should create a new room and display a success message                                  | **Pass**. The system created a new room, displaying success message                                                                                        | 2025-05-02     | Yuchen Dong |
| **Room creation fails due to network issues**   | The teacher is on the Room Creation page.        | The teacher clicks "Start Game" during a simulated server error. | The system should display an error message, such as "Room creation failed, please try again."      | **Pass**. The error message appeared as expected.                                                                                                          | 2025-05-02     | Yuchen Dong |
| **Teacher views the generated room code**       | The teacher successfully creates a room.         | The room code is displayed.                                      | The system should display the room code in a clear and readable format.                            | **Pass**. The room code was displayed correctly and was easy to read.                                                                                      | 2025-05-02     | Yuchen Dong |
| **Teacher views the invitation link or roomId** | The teacher successfully creates a room.         | The invitation link or roomId is displayed.                      | The system should display the invitation link or roomId, allowing the teacher to click or copy it. | **Pass** Show both room id and link for student                                                                                                            | 2025-05-02     | Yuchen Dong |
| **Restrict creating another room**              | A room already exists.                           | The teacher clicks "Start Game" again.                           | The system should prompt that a room already exists, preventing new room creation.                 | **Not Pass**.<br />**Reason:** The logic change a bit here, now allow tutor logou and create a new room.<br />**Fix: No need**                             | 2025-05-02     | Yuchen Dong |
| **Teacher exits the Room Creation page**        | The teacher is on the Room Creation page.        | The teacher clicks "Back" or "Cancel."                           | The system should return to the homepage or the previous page without creating a new room.         | **Not Pass**.<br />**Reason:** The logic change a bit here, now room create page is like a component in facilatator page (see below)<br />**Fix: No need** | 2025-05-02     | Yuchen Dong |

### Summary

This testing process used the automated testing framework Playwright, covering all tests across multiple browsers, including Chrome, Safari, and Firefox, as well as various device sizes such as mobile, tablet, and desktop.

## 🎯 Acceptance Test Report: Facilitator Page Functionality

### Test Scenarios and Results

| Scenario                       | Given                                                                   | When                                                                            | Then                                                                                       | Result                                                        | Last Test Date | Tester |
| ------------------------------ | ----------------------------------------------------------------------- | ------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | ------------------------------------------------------------- | -------------- | ------ |
| Room ID is not created         | The facilitator is on the Facilitator Page and no room has been created | The page loads                                                                  | The Create Room component should be visible, and no room info is displayed                 | **Pass**. The Create Room component appeared as expected.     | 2025‑05‑05     | Xinyi  |
| Room ID is created             | The facilitator has already created a room                              | The page loads or navigates to "Room ID" tab                                    | The Room ID should be displayed in the RoomIdDisplay component                             | **Pass**. Room ID was correctly shown.                        | 2025‑05‑05     | Xinyi  |
| Tab selection changes content  | The facilitator is on the Facilitator Page                              | The user clicks on different control buttons (Room ID, Choose Role, Game, Vote) | The main content panel should update accordingly                                           | **Pass**. All tabs updated content as expected.               | 2025‑05‑05     | Xinyi  |
| Player list displays correctly | The facilitator has players in the room                                 | The page is on Room ID or Choose Role tab                                       | Joined and Role Selected players should be shown in separate sections with correct avatars | **Pass**. Player lists rendered correctly with expected data. | 2025‑05‑05     | Xinyi  |
| Game page is displayed         | The facilitator has selected the “Game” tab and a room exists           | The tab is selected                                                             | The GamePage component should be rendered                                                  | **Pass**. The GamePage loaded successfully.                   | 2025‑05‑05     | Xinyi  |
| Vote page is displayed         | The facilitator selects the “Vote” tab and a room exists                | The tab is selected                                                             | The TutorFinishVotePage component should be rendered                                       | **Pass**. The Vote page rendered correctly.                   | 2025‑05‑05     | Xinyi  |
| Choose Role page is displayed  | The facilitator selects the “Choose Role” tab and a room exists         | The tab is selected                                                             | The ChooseRolePage component should be rendered                                            | **Pass**. ChooseRolePage appeared correctly.                  | 2025‑05‑05     | Xinyi  |

### Summary

All test scenarios for the **Facilitator Page** passed successfully. The tab navigation logic, player display, and conditional rendering of page content behave as expected based on the application's current state. The page meets all core functional acceptance criteria.

## 🎲 Acceptance Test Report: Choose Role Page Functionality

### Test Scenarios and Results

|                          **Scenario**                          | **Given**                                       | **When**                                        | **Then**                                                                                                                                                                   | **Result**                                                                                                                                                   | Last Test Date | Tester      |
| :------------------------------------------------------------: | ----------------------------------------------- | ----------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------- | :---------- |
|      **System displays positions and groups as a circle**      | The player is on the role selection page.       | The page is loaded.                             | The system should display the positions and groups around the board as a circle for selection.                                                                             | **Pass**. The positions and groups were displayed correctly in a circular layout for the player to choose from.                                              | 2025-05-04     | Yuchen Dong |
|     **System indicates chosen and unavailable positions**      | A position has been selected by a player.       | The player views the position selection screen. | The system should indicate which positions have been chosen and which are unavailable.                                                                                     | **Pass**. The system correctly indicated the chosen positions and disabled the unavailable ones, preventing further selection by other players.              | 2025-05-04     | Yuchen Dong |
|            **Player selects an unchosen position**             | The player is on the position selection screen. | The player selects an unchosen position.        | The system should allow the player to select the position and show that they are waiting for the game to start.                                                            | **Pass**. The player was able to select the unchosen position, and the system displayed a waiting status appropriately.                                      | 2025-05-04     | Yuchen Dong |
|        **Random assign button assigns player randomly**        | The player is on the role selection page.       | The player clicks the random assign button.     | The system should randomly assign the player to a role with available slots.                                                                                               | **Pass**. The player was randomly assigned to an available role with an empty slot, and the assignment was reflected on the selection screen.                | 2025-05-04     | Yuchen Dong |
|    **Player switches position, previous position vacated**     | The player has already selected a position.     | The player selects a new position.              | The system should remove the player from the previous position and assign them to the new position.                                                                        | **Pass**. The player was removed from the previous position, and the new position was assigned correctly; the previous position became available for others. | 2025-05-04     | Yuchen Dong |
| **System displays a message when a player selects a position** | The player has selected a position.             | The player enters a position.                   | The system should display a text message indicating which user has chosen which role and slot (e.g., "Player w has chosen role The Dutch Coalition Government in slot 1"). | **Pass**. The system displayed the message correctly, informing users about the player's selection.                                                          | 2025-05-04     | Yuchen Dong |

### Summary

All scenarios were tested, and each scenario passed successfully. The Choose Role Page meets the expected functionality as described in the acceptance criteria.

## 🚪 Acceptance Test Report: EnterRoom Page Functionality

### Test Scenarios and Results

| Scenario                                                      | Given                                                                                | When                                                                                             | Then                                                                                                                                                          | Result                                                                                                                              | Last Test Date | Tester      |
| ------------------------------------------------------------- | ------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------- | -------------- | ----------- |
| User enters valid username and room number                    | The user is on the Enter page                                                        | The user enters a valid username (e.g., "kk") and room number (e.g., "123")                      | Console should display "Username and room number provided: kk 123," indicating successful receipt of username and room number                                 | **Pass**. Console displayed the correct username and room number.                                                                   | 2025-05-04     | Yuchen Dong |
| User clicks the "Start Game" button                           | The user is on the Enter page and has entered a valid username and room number       | The user clicks the "START GAME" button                                                          | Console should display "Start button clicked," and WebSocket connection should initiate                                                                       | **Pass**. Console displayed button click information, and WebSocket connection initiated.                                           | 2025-05-04     | Yuchen Dong |
| WebSocket connection succeeds                                 | The user has clicked "START GAME"                                                    | WebSocket connection is established                                                              | Console should display "WebSocket connected"                                                                                                                  | **Pass**. Console output showed "WebSocket connected," indicating a successful connection.                                          | 2025-05-04     | Yuchen Dong |
| User successfully joins the room                              | WebSocket is connected, and the server returns a 200 status                          | A response is received from the server and subscription to the room-specific topic is successful | Console should display "Success: Room 123 successfully joined," and the page should navigate to `ChooseRolePage` with state `{roomId: 123, playerName: "kk"}` | **Pass**. Console displayed successful join information, and the page navigated to `ChooseRolePage` with correct state data.        | 2025-05-04     | Yuchen Dong |
| Public message displays user join information                 | The user has successfully joined the room                                            | Server sends join information to `/topic/room/123`                                               | The STOMP Room Creation Test page should display "Player kk has joint the game" in the Public Response section                                                | **Pass**. Public message displayed "Player kk has joint the game" as expected.                                                      | 2025-05-04     | Yuchen Dong |
| User attempts to rejoin the same room with the same username  | The user has already joined a room with the username "kk" and room number "123"      | The user clicks "START GAME" again                                                               | Console should display an error message "Join: Player name already exists," and the page should not navigate to `ChooseRolePage`                              | **Pass**. Console displayed "Player name already exists" error, and rejoin attempt failed as expected.                              | 2025-05-04     | Yuchen Dong |
| User attempts to join the same room with a different username | The user has already joined room "123" with username "kk"                            | The user enters a new username (e.g., "kkk") and clicks "START GAME"                             | Console should display success message, and the page should navigate to `ChooseRolePage` with new username                                                    | **Pass**. Console displayed success message, and the page navigated to `ChooseRolePage` with the new username "kkk".                | 2025-05-04     | Yuchen Dong |
| Button color changes on hover                                 | The user is on the Enter page                                                        | The user hovers over the "START GAME" button                                                     | Button color should change from dark gray to light gray, and revert to dark gray when the mouse is moved away                                                 | **Pass**. Button color changed as expected on hover.                                                                                | 2025-05-04     | Yuchen Dong |
| User submits without entering username or room number         | The user is on the Enter page without entering a username or room number             | The user clicks the "START GAME" button                                                          | An alert should display "Please enter both username and room number."                                                                                         | **Pass**. Alert displayed with correct message as expected.                                                                         | 2025-05-04     | Yuchen Dong |
| User enters only spaces or symbols as username                | The user is on the Enter page                                                        | The user enters a username with only spaces or symbols and clicks "START GAME"                   | Console should display success message, and the STOMP Room Creation Test page should display "Player [symbol] has joint the game" in Public Response          | **Pass**. Console and test page displayed join information for username containing symbols, e.g., "Player 。。 has joint the game." | 2025-05-04     | Yuchen Dong |
| Different port access test                                    | The user accesses the Enter page on a different port (e.g., `http://localhost:3001`) | The user enters a unique username and room number and clicks "START GAME"                        | WebSocket connection should be successful, and the page should navigate to `ChooseRolePage`                                                                   | **Pass**. Join was successful on a different port, and page navigation occurred as expected.                                        | 2025-05-04     | Yuchen Dong |
| Network reconnect test                                        | The user is on the Enter page with restored network connectivity                     | The user clicks "START GAME"                                                                     | WebSocket should automatically reconnect, and console should display "WebSocket connected"                                                                    | **Pass**. WebSocket reconnected successfully, and console displayed connection message.                                             | 2025-05-04     | Yuchen Dong |
| Player's data is synchronized upon room join                  | A player joins a room with a unique username and room ID.                            | The join operation returns status 200 and the player enters the room.                            | The system should synchronize relevant data to player.                                                                                                        | **Pass**. System will restore data relevant to player even happened before player join room                                         | 2025-05-04     | Yuchen Dong |

### Summary

All scenarios were tested and passed successfully. The Enter page meets the expected functionality as specified in the acceptance criteria.

## 🚪 Acceptance Test Report: Sync Data Functionality

### Test Scenarios and Results

| **Scenario**                                             | **Given**                                                                      | **When**                                                          | **Then**                                                                                                               | **Result**                                                                                                                                                                   | **Last Test Date** | **Tester**  |
| -------------------------------------------------------- | ------------------------------------------------------------------------------ | ----------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ | ----------- |
| **Sync prior room data on player join**                  | A player joins a room after others have already entered and performed actions. | The player enters the room with a valid username and room number. | The system should synchronize all relevant pre-join data (e.g., selected roles, arguments) to the newly joined player. | **Pass**. The player received accurate and complete sync data, reflecting actions that occurred before they joined.                                                          | 2025-05-04         | Yuchen Dong |
| **Resubscribe and restore state on player page refresh** | A player is already in the room and refreshes the browser tab.                 | The page reloads.                                                 | The system should re-establish subscriptions and restore the previous room state, including all necessary data.        | **Partial Pass**. Subscriptions and other data were restored, but vote/pass-related data was not fully restored.<br /><br />**Reason:** restore vote data not implement yet. | 2025-05-04         | Yuchen Dong |
| **Resubscribe and restore state on tutor page refresh**  | The tutor is already in the room and refreshes the browser tab.                | The page reloads.                                                 | The system should re-establish subscriptions and restore tutor’s full state as a special user role.                    | **Not Pass**. Tutor’s data was not restored<br />**Reason:** Finding ..                                                                                                      | 2025-05-04         | Yuchen Dong |

## 🚪 Acceptance Test Report: Dice Functionality

### Test Scenarios and Results

| **Scenario**                                                                 | **Given**                                               | **When**                                 | **Then**                                                                                         | **Result**                                                                                               | **Last Test Date** | **Tester**  |
| ---------------------------------------------------------------------------- | ------------------------------------------------------- | ---------------------------------------- | ------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------- | ------------------ | ----------- |
| **Player sees 🎲 during their turn and “Check Result” during others’ turns** | A player is in the game session.                        | It becomes the player’s turn.            | The UI should display a 🎲 icon for the current player and “Check Result” for all other players. | **Pass**. The interface correctly showed 🎲 on the active player’s screen and “Check Result” for others. | 2025-05-01         | Yuchen Dong |
| **Dice roll animation is synchronized across players**                       | The player is on the Dice screen during their turn.     | The player rolls the dice.               | All players’ screens should show the same synchronized rolling animation.                        | **Pass**. All players observed the same rolling animation triggered by the dice roll.                    | 2025-05-01         | Yuchen Dong |
| **All players see the same final dice value**                                | A dice roll has been initiated and animation completed. | The dice result is revealed.             | All players should see the exact same dice value on their screen.                                | **Pass**. Dice values were consistent across all screens after the roll.                                 | 2025-05-01         | Yuchen Dong |
| **Result display reflects pros and cons after animation**                    | The dice animation has completed.                       | The game proceeds to result calculation. | The result shown should match the defined pros and cons of the player’s action.                  | **Pass**. Results were accurately calculated and displayed based on pros and cons.                       | 2025-05-01         | Yuchen Dong |
| **Player can toggle dice/result display at any time**                        | The player is in a session.                             | The player clicks the toggle button.     | The dice/result display should open or close accordingly.                                        | **Pass**. The toggle correctly opened or hid the dice/result panel at any time.                          | 2025-05-01         | Yuchen Dong |

### Summary

All scenarios were tested and passed successfully. The Dice Functionality meets the expected functionality as specified in the acceptance criteria.

## 🚪 Acceptance Test Report: Timer Functionality

### Test Scenarios and Results

| **Scenario**                                        | **Given**                                                         | **When**                                                | **Then**                                                                                          | **Result**                                                                     | **Last Test Date** | **Tester**  |
| --------------------------------------------------- | ----------------------------------------------------------------- | ------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ | ------------------ | ----------- |
| **Synchronized phase timer displayed to all users** | The game enters a specific phase that requires a countdown.       | The timer starts for that phase.                        | All students should see the same countdown timer, accurately synced across all clients.           | **Pass**. Countdown timer was displayed identically for all users in the room. | 2025-05-03         | Yuchen Dong |
| **Timer remains accurate across page reloads**      | A student refreshes the page mid-countdown.                       | The page reloads during an active countdown phase.      | The countdown timer should resume from the correct remaining time without resetting or desyncing. | **Pass**. Timer resumed accurately after refresh with no desynchronization.    | 2025-05-03         | Yuchen Dong |
| **Timer unaffected by disconnect/reconnect events** | A student temporarily loses connection (e.g., closes laptop lid). | The student reconnects during the same countdown phase. | The timer should continue displaying the correct remaining time without restarting.               | **Pass**. Reconnected client restored accurate timer state seamlessly.         | 2025-05-03         | Yuchen Dong |

## 🧪 Acceptance Test Report: Pros & Cons Functionality

### Test Scenarios and Results

| Scenario                                      | Given                                                                  | When                                              | Then                                                                                     | Result                                                | Last Test Date | Tester       |
|----------------------------------------------|------------------------------------------------------------------------|---------------------------------------------------|------------------------------------------------------------------------------------------|-------------------------------------------------------|----------------|--------------|
| Student adds a pro/con argument              | The student is on the argument input form with typing access          | The student submits a new argument               | The argument should appear below and be sent to the backend via STOMP.                  | Pass. Argument was saved, synced, and displayed.      | 2025‑05‑06     | Jiayuan Li   |
| Others see the argument in real time         | Another student has just added a pro/con argument                     | A different student is on the same page          | The newly added argument should appear in their list without refresh.                   | Pass. Broadcast received and rendered in real-time.   | 2025‑05‑06     | Jiayuan Li   |
| Only author can delete own argument          | Multiple students have arguments on the board                         | A student clicks delete on someone else’s argument | The delete option should be disabled or rejected.                                       | Pass. Delete not allowed for unauthorized arguments.  | 2025‑05‑06     | Jiayuan Li   |
| Tutor validates argument                     | Tutor is on the ProsCard with `valid` checkbox visible                | Tutor checks the checkbox for an argument        | The argument should update visually and notify others via WebSocket.                   | Pass. Argument marked valid and highlighted in green. | 2025‑05‑06     | Jiayuan Li   |
| Valid arguments show green highlight         | Argument is marked valid by a tutor                                   | Student view loads the arguments                 | The argument should have a green background.                                            | Pass. Valid style rendered correctly.                 | 2025‑05‑06     | Jiayuan Li   |

### Summary

All five scenarios for the **Pros & Cons** interaction were tested and passed successfully.  
Functionality including argument creation, permission control, real-time updates, and tutor validation worked as expected across multiple roles and clients.


## 🚪 Acceptance Test Report: Chat Functionality

### Test Scenarios and Results

|                   **Scenario**                   | **Given**                                                                          | **When**                                           | **Then**                                                                                | **Result**                                                                              | **Last Test Date** | **Tester**  |
| :----------------------------------------------: | ---------------------------------------------------------------------------------- | -------------------------------------------------- | --------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------ | :---------- |
|   **Public messages broadcast to all players**   | Two players are in the same room, “Public” tab active.                             | Player A sends “Hello World” in Public channel.    | Both Player A and Player B see the new message instantly in their Public chat list.     | **Pass**. Message appeared for all connected clients within < 200 ms.                   | 2025‑05‑05         | Sixuan Chen |
| **Private channel visible only to role members** | A player is on the “Private” tab; another role views Public.                       | Player A sends a message in Private channel.       | Only players with the same role receive and render the message; others receive nothing. | **Pass**. Message visible exclusively to role members; no leakage to Public tab.        | 2025‑05‑05         | Sixuan Chen |
|  **Team‑to‑Team channel unread badge updates**   | Player A opens Public; Player B (different role) selects Team channel targeting A. | Player B sends a message.                          | Team‑to‑Team tab in Player A’s UI shows a red unread badge count 1.                     | **Pass**. Badge incremented to 1 and cleared after Player A switches to that Team chat. | 2025‑05‑05         | Sixuan Chen |
|    **Dropdown selects target team correctly**    | Player chooses “Team to Team” tab.                                                 | Player clicks dropdown and selects “Saudi Arabia”. | Chat header shows “Saudi Arabia”; subsequent messages use combined channel ID.          | **Pass**. Channel ID changed; messages stored under unique hash.                        | 2025‑05‑05         | Sixuan Chen |
| **Message history loads on first subscription**  | Player refreshes page with existing chat history on server.                        | ChatBox mounts and subscribes.                     | Previous messages populate list before new ones stream in.                              | **Pass**. History fetched via REST and rendered before live updates.                    | 2025‑05‑05         | Sixuan Chen |
|     **Unread badge resets after tab change**     | Player has 3 unread messages in Private channel.                                   | Player clicks “Private” tab.                       | Badge counter for Private resets to 0.                                                  | **Pass**. Badge cleared immediately upon tab activation.                                | 2025‑05‑05         | Sixuan Chen |
|      **WebSocket disconnect prevents send**      | Simulate network drop (close WS).                                                  | Player attempts to send a message.                 | Console logs “WebSocket not connected” and message is not dispatched.                   | **Pass**. Safeguard triggered; no message lost / no JS error.                           | 2025‑05‑05         | Sixuan Chen |

### Summary

All scenarios passed, confirming that the **ChatBox component** and its underlying **useStompClient** integration meet the specified functional and robustness requirements.

## 🎯 Acceptance Test Report: Set Objectives Page Functionality

### Test Scenarios and Results

| Scenario                                                 | Given                                                                                | When                                                   | Then                                                                                                                        | Result                                                                                     | Last Test Date | Tester |
| -------------------------------------------------------- | ------------------------------------------------------------------------------------ | ------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | -------------- | ------ |
| User selects objectives                                  | The user is on the Set Objectives page                                               | The user clicks on an objective button                 | The objective should be marked as selected, and the button should visually change to indicate it is selected.               | **Pass**. The objective was correctly marked as selected, and the button changed visually. | 2025‑05‑05     | Xinyi  |
| User deselects an objective                              | The user is on the Set Objectives page and has selected an objective                 | The user clicks on the selected objective button again | The objective should be removed from the selected list, and the button should visually change to indicate it is deselected. | **Pass**. The objective was removed, and the button changed visually.                      | 2025‑05‑05     | Xinyi  |
| User adds a custom objective                             | The user is on the Set Objectives page and has entered a custom objective            | The user clicks on the add button                      | The custom objective should be added to the objectives list, and the input field should be cleared.                         | **Pass**. The custom objective was added, and the input field was cleared.                 | 2025‑05‑05     | Xinyi  |
| User selects more than three objectives                  | The user is on the Set Objectives page and has already selected three objectives     | The user attempts to select a fourth objective         | An alert should be displayed, and the fourth objective should not be added to the selected list.                            | **Pass**. The alert was displayed, and the fourth objective was not added.                 | 2025‑05‑05     | Xinyi  |
| User tries to proceed without selecting three objectives | The user is on the Set Objectives page and has not selected exactly three objectives | The user clicks on the NEXT button                     | An alert should be displayed indicating the need to select three objectives.                                                | **Pass**. The alert was displayed as expected.                                             | 2025‑05‑05     | Xinyi  |
| User proceeds after selecting three objectives           | The user is on the Set Objectives page and has selected exactly three objectives     | The user clicks on the NEXT button                     | The user should be navigated to the next page, and no alert should be displayed.                                            | **Pass**. The user was successfully navigated, and no alert was displayed.                 | 2025‑05‑05     | Xinyi  |
| User dismisses the alert                                 | The alert is displayed on the Set Objectives page                                    | The user clicks on the close button of the alert       | The alert should be dismissed.                                                                                              | **Pass**. The alert was successfully dismissed.                                            | 2025‑05‑05     | Xinyi  |

### Summary

All scenarios were tested, and each scenario passed successfully. The Set Objectives Page meets the expected functionality as described in the acceptance criteria.

## 🏅 Acceptance Test Report: Voting Page Functionality

### Test Scenarios and Results

|                   **Scenario**                   | **Given**                                                     | **When**                                        | **Then**                                                                                                                               | **Result**                                                        | Last Test Date | Tester      |
| :----------------------------------------------: | ------------------------------------------------------------- | ----------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | -------------- | :---------- |
| **Page renders headings and buttons correctly**  | The player navigates to the Voting Page URL.                  | The page loads.                                 | The system should display three headings (“Voting Time”, “Shape the Future…”, “Your Vote Matters!”) and two party buttons with images. | **Pass**. All headings, images, and buttons rendered as designed. | 2025‑05‑05     | Sixuan Chen |
|    **Player selects the Establishment party**    | The player is on the Voting Page.                             | The player clicks “Vote for Stability”.         | The Establishment button should highlight (green background) and Redux state `selectedParty` becomes `"establishment"`.                | **Pass**. Button highlighted and state updated.                   | 2025‑05‑05     | Sixuan Chen |
|       **Player selects the Radical party**       | The player is on the Voting Page.                             | The player clicks “Support Radical Change”.     | The Radical button should highlight (red background) and Redux state `selectedParty` becomes `"radical"`.                              | **Pass**. Button highlighted and state updated.                   | 2025‑05‑05     | Sixuan Chen |
|  **Submit button enabled only after selection**  | The player has not chosen a party.                            | The player views the “Submit Vote” button.      | The button should be disabled.                                                                                                         | **Pass**. The button was disabled until a party was chosen.       | 2025‑05‑05     | Sixuan Chen |
|           **Vote submission succeeds**           | The player has selected a party and has an assigned role.     | The player clicks “Submit Vote”.                | The system should dispatch `submitVote`, send a STOMP message to `/app/vote/{roomId}`, and navigate to `/election-result`.             | **Pass**. STOMP message sent and navigation occurred.             | 2025‑05‑05     | Sixuan Chen |
|    **Error shown when roles are unassigned**     | The player has selected a party, but `roleName` is `null`.    | The player clicks “Submit Vote”.                | The system should display the error “The roles have not been assigned yet, so voting is impossible.”                                   | **Pass**. Error message rendered under headings.                  | 2025‑05‑05     | Sixuan Chen |
|        **Duplicate submission prevented**        | The player has already submitted a vote (`submitted = true`). | The player clicks the “Vote Submitted!” button. | The button remains disabled and no additional STOMP message is sent.                                                                   | **Pass**. No duplicate message observed; button stayed disabled.  | 2025‑05‑05     | Sixuan Chen |
| **Party buttons ignore clicks after submission** | A vote has been submitted (`submitted = true`).               | The player clicks either party button again.    | No change should occur to the highlighted selection or Redux state.                                                                    | **Pass**. Additional clicks had no effect.                        | 2025‑05‑05     | Sixuan Chen |

### Summary

All eight scenarios were executed across Chrome, Safari, and Firefox using Playwright automated scripts at desktop.  
Every scenario passed, confirming that the **Voting Page** meets the acceptance criteria for rendering, interaction, state management, error handling, and navigation.

## 🏆 Acceptance Test Report: Election Result Page Functionality

### Test Scenarios and Results

|                       **Scenario**                        | **Given**                                                 | **When**                                                | **Then**                                                                                                                    | **Result**                                                        | Last Test Date | Tester      |
| :-------------------------------------------------------: | --------------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | -------------- | :---------- |
|  **Waiting screen is displayed if voting not finished**   | Not all team leaders have submitted votes.                | The Election Result Page loads.                         | The page should show the message “Waiting for other teams to finish voting…” and no vote totals.                            | **Pass**. Message displayed; no results rendered.                 | 2025‑05‑05     | Sixuan Chen |
|   **Votes and roles are rendered after results arrive**   | STOMP sends a `finishVote` message with vote totals.      | The page receives the results.                          | Two `FactionBlock` cards should render with correct totals and role avatars.                                                | **Pass**. Support 10 vs Radical 7 and matching avatars displayed. | 2025‑05‑05     | Sixuan Chen |
|      **Negotiation alert appears when totals < 10**       | Result JSON has `"needNegotiation": true`.                | The page renders the results.                           | A yellow banner should display “Votes below 10! Negotiation is required.” and the first negotiation target.                 | **Pass**. Alert shown with correct first target text.             | 2025‑05‑05     | Sixuan Chen |
| **Proceed button enabled only when negotiation required** | 1) `needNegotiation = true` 2) `needNegotiation = false`. | The page renders.                                       | 1) Button is enabled and labelled “Proceed to Negotiations”.<br>2) Button is disabled and labelled “No Negotiation Needed”. | **Pass**. Button state and label matched both cases.              | 2025‑05‑05     | Sixuan Chen |
|   **Clicking proceed navigates to second‑voting page**    | `needNegotiation = true`, button enabled.                 | The player clicks the “Proceed to Negotiations” button. | `navigate("/second-voting")` should be triggered.                                                                           | **Pass**. Navigation occurred.                                    | 2025‑05‑05     | Sixuan Chen |
|       **Avatar fallback handled for unknown roles**       | Result includes a role name without a mapped image.       | The page renders avatars.                               | Avatar should render with empty `src` but still allocate layout space (placeholder).                                        | **Pass**. Placeholder avatar rendered; layout intact.             | 2025‑05‑05     | Sixuan Chen |

### Summary

All six scenarios were executed across Chrome, Safari, and Firefox using automated Playwright scripts on both desktop.  
Every scenario passed, confirming that the **Election Result Page** fulfils the acceptance criteria for loading states, result presentation, negotiation handling, navigation control, and avatar rendering.

## 📚 Acceptance Test Report: Tutor Finish Vote Page Functionality

### Test Scenarios and Results

|                        **Scenario**                        | **Given**                                                        | **When**                                                                               | **Then**                                                                                                    | **Result**                                                          | Last Test Date | Tester      |
| :--------------------------------------------------------: | ---------------------------------------------------------------- | -------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------- | -------------- | :---------- |
|          **Waiting panel shows before any votes**          | No team has submitted a vote.                                    | The Tutor Finish Vote Page loads.                                                      | A header “Waiting for vote – Room X” appears and every team card shows “Not Voted”.                         | **Pass**. Header rendered and all cards in “Not Voted” state.       | 2025‑05‑05     | Sixuan Chen |
|             **Vote cards update in real‑time**             | STOMP broadcasts a vote from “Saudi Arabia”.                     | The page receives the update.                                                          | The “Saudi Arabia” card switches to green label “Establishment” (or red “Radical Shift”).                   | **Pass**. Card colour and label updated instantly.                  | 2025‑05‑05     | Sixuan Chen |
| **“Finish Vote” button enables only when all teams voted** | Every team now has a vote recorded.                              | Tutor observes bottom controls.                                                        | Button text changes to “Finish Vote” (enabled) and helper text says “All teams have voted, you may finish.” | **Pass**. Button enabled exactly when last vote arrived.            | 2025‑05‑05     | Sixuan Chen |
|    **Finishing vote sends request and handles spinner**    | All teams have voted and Tutor clicks “Finish Vote”.             | The request is in flight.                                                              | Button shows spinning “Processing…”, disables further clicks, then re‑enables on success.                   | **Pass**. Spinner displayed during API call, cleared after success. | 2025‑05‑05     | Sixuan Chen |
|        **Negotiation panel toggles and continues**         | The backend has negotiation results (`negotiations.length > 0`). | Tutor clicks “Show Details”, inspects lists, then presses “Continue to Final Results”. | Detailed agree/disagree lists expand; “Continue to Final Results” navigates to `/agreement-result`.         | **Pass**. Lists rendered; navigation executed.                      | 2025‑05‑05     | Sixuan Chen |
|        **Refresh button preserves current mapping**        | Tutor clicks “Refresh Status”.                                   | Redux already contains current vote map.                                               | `setAllStatus` re‑dispatches without altering existing votes or order.                                      | **Pass**. No data loss; UI unchanged.                               | 2025‑05‑05     | Sixuan Chen |
|          **Debug button sets all teams to voted**          | Tutor clicks “Debug: Set All Voted”.                             | The mock handler runs.                                                                 | Every team card alternates Establishment/Radical, and “Finish Vote” button becomes enabled.                 | **Pass**. Mock votes applied; button enabled.                       | 2025‑05‑05     | Sixuan Chen |

### Summary

Seven key scenarios covering live vote updates, completion logic, negotiation handling, and tutor controls were executed in Chrome, Safari, and Firefox via Playwright scripts.  
All scenarios passed, confirming that the **Tutor Finish Vote Page** behaves correctly for real‑time voting supervision, safe completion, and negotiation continuation.

## 🗳️ Acceptance Test Report: Second-Round Voting Functionality

### Test Scenarios and Results

| Scenario                                        | Given                                                            | When                                          | Then                                                                                 | Result                                                | Last Test Date | Tester       |
|------------------------------------------------|------------------------------------------------------------------|-----------------------------------------------|--------------------------------------------------------------------------------------|-------------------------------------------------------|----------------|--------------|
| Negotiation banner is shown when votes < 10    | The voting result includes `needNegotiation = true`              | The student navigates to SecondVotingPage     | A banner should appear with explanation and target party                             | Pass. Banner shown correctly.                         | 2025‑05‑06     | Jiayuan Li  |
| Student agrees or disagrees on target          | Redux contains a negotiation target and voting is allowed        | Student clicks on Agree or Disagree button    | STOMP message is sent, and result is added to Redux                                 | Pass. STOMP payload matched and Redux updated.        | 2025‑05‑06     | Jiayuan Li   |
| Target image and title shown matches negotiation party | Target is “Current Political…” or “Radical…”               | Page renders                                  | Correct image (`scale.jpg` or `radical.jpg`) and title are shown                    | Pass. Image and text matched current target.          | 2025‑05‑06     | Jiayuan Li   |

### Summary

This sprint’s **Second-Round Voting** interface passed all core user flow tests.  
Students were able to receive negotiation context, interact with the voting interface, and see proper visual feedback based on target content.

## 📊 Acceptance Test Report: Negotiation Result Display

### Test Scenarios and Results

| Scenario                                               | Given                                                       | When                                     | Then                                                                                      | Result                                                | Last Test Date | Tester       |
|--------------------------------------------------------|-------------------------------------------------------------|------------------------------------------|-------------------------------------------------------------------------------------------|-------------------------------------------------------|----------------|--------------|
| Waiting screen appears before vote completion          | Redux negotiation result is null or incomplete              | Student enters AgreementResultPage       | A waiting message should be displayed with no avatars or buttons shown                   | Pass. Waiting UI displayed correctly.                 | 2025‑05‑06     | Jiayuan Li   |
| Results render with avatars after 7 votes              | 7 roles have voted and data is stored in negotiationResult  | Page loads or updates                     | Agree/Disagree avatars render in circles with correct role mappings                      | Pass. Avatar count matched vote data.                 | 2025‑05‑06     | Jiayuan Li   |
| Unknown role fallback handled                         | Result includes a role not mapped to any image              | Page renders                              | Avatar appears blank but maintains layout consistency                                     | Pass. Layout preserved; no error.                     | 2025‑05‑06     | Jiayuan Li   |
| "CONTINUE" button triggers game navigation             | Voting completed and user clicks CONTINUE                   | Button is clicked                         | User should navigate to `/main-game` route                                                | Pass. Navigation triggered successfully.              | 2025‑05‑06     | Jiayuan Li  |

### Summary

The **Negotiation Result Page** passed all functional display and routing tests.  
It properly handles both complete and incomplete data states and renders visual results and fallback UI without requiring a page refresh.


---

## 📅 Test in April 2025

### ActionServiceImplTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**
This report documents the **31** unit tests in **`ActionServiceImplTest`**, which verify the behavior of `ActionServiceImpl`’s methods under various scenarios including normal operation, boundary conditions, error handling, and null-input safety.

**2. Test Scope & Object**  
| Item | Description |
|-------------------------|---------------------------------------------------------------------------------------------------------|
| **Class under test** | `com.example.des.services.impl.ActionServiceImpl` |
| **Methods exercised** | `storeAction`, `getActionJson`, `getActionJsonsByRound`, `addAction`, `addArgumentForRoom`,<br>`removeArgumentForRoom`, `getCurrentAction`, `getCurrentArguments`,<br>`updateArgumentForRoom`, `rollDice`, `calculateScore`, `getActionsForCurrentRound` |
| **Collaborators mocked**| `RedisService`, `RoleHolder`, `GameService`, `ObjectMapper`, `TimerBuilder` |

**3. Test Environment**  
| Category | Details |
|------------------------|------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**
| Technique | Application |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – `storeAction`: round ∈ {positive, zero, negative}<br>– `getActionJson`: redis returns non-null / null / empty string<br>– `addAction`: game exists vs. null, valid vs. invalid state |
| **Boundary-Value Analysis** | – `round` at 0 and –1<br>– dice values at [1,1] and [6,6]<br>– `actionDto.description` at `null` and `""` |
| **Exception Testing** | – JSON serialization failure in `storeAction`<br>– JSON deserialization failure in `getActionsForCurrentRound`<br>– null-parameter calls throw or return null |
| **State Verification** | – `addAction`: first vs. non-first action triggers `confirmAction` and `setArgumentTimer` appropriately<br>– lock/unlock usage in invalid-state errors |

**5. Test Cases Summary**

| #   | Test Method                                              | Scenario                                                 | Expected Behaviour                                                                           | Status |
| --- | -------------------------------------------------------- | -------------------------------------------------------- | -------------------------------------------------------------------------------------------- | ------ |
| 1   | `testStoreAction`                                        | Valid call to `storeAction`                              | Invoke `redisService.putHash("room123:round1:", "Russia", action)`                           | Passed |
| 2   | `testStoreActionWithBoundaryRoundValues`                 | `round = 0` and `round = -1`                             | Still call `redisService.putHash` for both boundary values                                   | Passed |
| 3   | `testStoreAction_JsonException`                          | `redisService.putHash` throws `JsonProcessingException`  | Exception is propagated                                                                      | Passed |
| 4   | `testStoreAction_NullParameters`                         | `action = null`                                          | Still call `redisService.putHash` with `null`                                                | Passed |
| 5   | `testGetAction`                                          | Valid `getActionJson` return                             | Return `"someJsonString"`                                                                    | Passed |
| 6   | `testGetActionJson_NotExist`                             | Redis returns `null`                                     | Return `null`                                                                                | Passed |
| 7   | `testGetActionJson_NullParameters`                       | `roomId = null` or `role = null`                         | Return `null`                                                                                | Passed |
| 8   | `testGetActionByRound`                                   | `roleHolder.getRoleMap()` empty                          | Return list from `redisService.getMultiHash`                                                 | Passed |
| 9   | `testGetActionJsonsByRoundWithEmptyRoleMap`              | `roleMap` empty                                          | Return empty list                                                                            | Passed |
| 10  | `testGetActionJsonsByRound_NonEmptyRoleMap`              | Multiple roles in `roleHolder.getRoleMap()`              | Return actions for all roles                                                                 | Passed |
| 11  | `testUpdateAction_SuccessfullyUpdate`                    | First `addAction` when `currentAction` is empty          | Call `updateCurrentAction`, `confirmAction`, `setArgumentTimer`                              | Passed |
| 12  | `testUpdateAction_GameNotFound`                          | `gameService.getGameContext` returns `null`              | Throw `Exception("Game not found for room: 123")`                                            | Passed |
| 13  | `testAddAction_InvalidGameState`                         | `turnStatus != ACTION_FORMATION`                         | Throw exception `"Cannot add action: game is not in ACTION_FORMATION phase"` and lock/unlock | Passed |
| 14  | `testUpdateActionEmptyDescription`                       | `actionDto.description = ""`                             | Call `updateCurrentAction("")`                                                               | Passed |
| 15  | `testAddAction_NotFirstAction`                           | Non-first action (existing description)                  | Return `false`; do **not** call `confirmAction` or `setArgumentTimer`                        | Passed |
| 16  | `testAddAction_NullParameters`                           | `actionDto = null` or `roomId = null`                    | Throw exception                                                                              | Passed |
| 17  | `testAddArgumentForRoom`                                 | Valid `addArgumentForRoom`                               | Set argument `round` and `role`, then call `game.addArgument`                                | Passed |
| 18  | `testRemoveArgumentForRoom`                              | Valid `removeArgumentForRoom`                            | Call `game.removeArgument`                                                                   | Passed |
| 19  | `testGetCurrentActionWhenGameIsNull`                     | `gameService.getGameContext` returns `null`              | Return `null`                                                                                | Passed |
| 20  | `testGetCurrentArgumentsWhenGameIsNull`                  | `gameService.getGameContext` returns `null`              | Return `null`                                                                                | Passed |
| 21  | `testGetCurrentArgumentsMultipleElements`                | `currentAction.arguments` contains multiple elements     | Return set with 2 elements                                                                   | Passed |
| 22  | `testUpdateArgumentForRoom`                              | Matching `description` in arguments                      | Mark argument `valid = true`                                                                 | Passed |
| 23  | `testUpdateArgumentForRoom_NoMatchingDescription`        | No argument matches `description`                        | Do **not** change any argument                                                               | Passed |
| 24  | `testRollDice`                                           | Valid `rollDice` call                                    | Return list of size 2 with values ∈ [1,6] and call `action.setDiceList`                      | Passed |
| 25  | `testCalculateScore_Success`                             | Valid `calculateScore` with support and oppose arguments | Compute `pros=1, cons=1, diceSum=7, totalScore=7`                                            | Passed |
| 26  | `testCalculateScore_EmptyArguments`                      | `currentAction.arguments` empty                          | Throw `Exception("Oops! the action is empty")`                                               | Passed |
| 27  | `testCalculateScore_EmptyDice`                           | `rollDice` returns empty list                            | Throw `Exception("Oops! the dice is empty")`                                                 | Passed |
| 28  | `testCalculateScore_MinimumDiceValues`                   | Dice values = [1,1]                                      | Compute `pros=1, cons=0, diceSum=2, totalScore=3`                                            | Passed |
| 29  | `testCalculateScore_MaximumDiceValues`                   | Dice values = [6,6]                                      | Compute `pros=0, cons=1, diceSum=12, totalScore=11`                                          | Passed |
| 30  | `testGetActionsForCurrentRound`                          | Valid `getActionsForCurrentRound` with 3 roles           | Return 3 actions; last one is `currentAction`                                                | Passed |
| 31  | `testGetActionsForCurrentRound_DeserializationException` | Malformed JSON from `getActionJson`                      | Throw `JsonProcessingException`                                                              | Passed |

**6. Execution Results**

| Metric        | Value   |
| ------------- | ------- |
| Total tests   | **31**  |
| Passed        | **31**  |
| Failed        | 0       |
| Total time    | 1.503 s |
| JVM exit code | 0       |

**Run Screenshot**

![ActionServiceImplTest](https://github.com/user-attachments/assets/26f8f7d7-007e-4efe-a84d-8a1019a7afe0)

**7. Analysis & Observations**

- **Null-Input coverage** : Add tests for each method to receive 'null' parameters to ensure that 'addAction', 'storeAction', and 'getActionJson' behave safely in case of exceptions or empty input.
- **Role Mapping Branch** : In addition to the empty mapping, multiple role scenarios were tested to verify that 'getActionJsonsByRound' can correctly handle any number of roles.
- **Boundary Value Testing** : Specialized verification was conducted on 'round' (0, -1) and 'dice' ([1,1], [6,6]) to enhance the robustness of the business under boundary conditions.
- **Abnormal scenario perfect** : outside the serialization failure, also added deserialization test failure, ensure `getActionsForCurrentRound` exception correctly.
- **Status and lock Verification** : The lock operation (' Lock '/' unlock ') and error message of 'addAction' in the invalid state are verified to ensure thread safety and correct error handling.

**8. Conclusion**
Through equivalence class partitioning, boundary value analysis and comprehensive exception testing, 'ActionServiceImplTest' now provides a high degree of coverage for the core logic, boundary conditions and error branches of 'ActionServiceImpl', effectively ensuring the correctness of behavior in common and extreme scenarios.

---

### AddFaceTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**  
This report documents the **6** unit tests in **`AddFaceTest`**, which verify the behavior of `RoleController`'s face‐adding and face‐query endpoints under various game states, input, and error conditions.

**2. Test Scope & Object**  
| Item | Description |
|-------------------------|----------------------------------------------------|
| **Class under test** | `com.example.des.controller.RoleController` |
| **Methods exercised** | `addFace(...)`, `getFaces(...)` |
| **Collaborators mocked**| `GameService`, `RoleService`, `StompMessageUtil` |

**3. Test Environment**  
| Category | Details |
|------------------------|------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Partitioned by:<br>– Game state: valid vs. invalid game ID<br>– Voting status: in‐vote, vote‐finished, normal play<br>– Role name: exists, not exists, `null` |
| **Boundary-Value Analysis** | Transitions at vote phase boundaries:<br>– Exactly when `isVoting == true`<br>– Exactly when `voteFinished == true`<br>– `roleName == null` as edge case |
| **State Verification** | Verified correct STOMP replies/broadcasts:<br>– `replyErr` vs. `replySuc` & `broadcastToRoom` calls<br>– No service invocation when early‐exit conditions met |

**5. Test Cases Summary**

| #   | Test Method                      | Scenario                                                                                   | Expected Behaviour                                                                                                                     | Status |
| --- | -------------------------------- | ------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| 1   | `testAddFace_GameInVotingPhase`  | Game is valid but currently in voting phase                                                | `replyErr(replyTo, BAD_REQUEST,"addFace","Game is already in voting phase")`; no calls to `RoleService`                                | Passed |
| 2   | `testAddFace_GameVoteFinished`   | Game is valid, not in voting, but vote has finished                                        | Same as test 1: error reply with "Game is already in voting phase"; no `RoleService` calls                                             | Passed |
| 3   | `testAddFace_AddSadFace_Success` | Valid game, normal play, adding a sad face                                                 | `roleService.addSadFace(...)` called once; then `broadcastToRoom(roomId,"addFace",vo)` and `replySuc(replyTo,"addFace",vo.toString())` | Passed |
| 4   | `testAddFace_RoleNotFound`       | Valid game, normal play, adding a smile face to non‐existent role                          | On `RoleNotFoundException`, `replyErr(replyTo, BAD_REQUEST,"addFace", exception.getMessage())`                                         | Passed |
| 5   | `testAddFace_NullRoleName`       | Valid game, normal play, `roleName == null` causes `IllegalArgumentException` from service | Caught by generic‐error branch ➔ `replyErr(replyTo, INTERNAL_SERVER_ERROR,"addFace","Unexpected error occurred.")`                     | Passed |
| 6   | `testGetFaces_RoleNotFound`      | `GET /faces/{roomId}/{roleName}` where role not found                                      | Returns `400 Bad Request` (via `ResponseEntity.badRequest()` in controller's `handleError`)                                            | Passed |

**6. Execution Results**

| Metric        | Value  |
| ------------- | ------ |
| Total tests   | **6**  |
| Passed        | **6**  |
| Failed        | 0      |
| Total time    | 896 ms |
| JVM exit code | 0      |

**Run Screenshot**  
![AddFaceTest](https://github.com/user-attachments/assets/a0d83ef1-dab9-45da-9c95-7c2f62012d72)

**7. Analysis & Observations**

- **Game‐state coverage**: Tested both in‐vote and post‐vote boundaries ensure no face additions are allowed outside normal play.
- **Role‐name partitions**: Covered valid names, non‐existent names (error path), and the `null` edge case (internal error).
- **Service invocation**: Verified no `RoleService` calls on early‐exit conditions; correct single call on success.
- **STOMP interactions**: Ensured the right combination of `replyErr` vs. `broadcastToRoom`+`replySuc` for each scenario.

**8. Conclusion**  
The `AddFaceTest` suite thoroughly exercises `RoleController`'s face‐adding and face‐retrieval logic across valid, invalid, boundary, and error partitions. The combination of equivalence‐class and boundary‐value analysis yields complete coverage for these features.

---

### ChatServiceImplTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**  
This report documents the **8** unit tests in **`ChatServiceImplTest`**, which verify the behavior of `ChatServiceImpl`'s `getChatHistory` and `storeChatHistory` methods under normal, boundary, and error conditions.

**2. Test Scope & Object**  
| Item | Description |
|-------------------------|-----------------------------------------------------------------------------------------|
| **Class under test** | `com.example.des.services.impl.ChatServiceImpl` |
| **Methods exercised** | `getChatHistory(String roomId, String channelId)`, `storeChatHistory(String roomId, String channelId, ChatMessageDto message)` |
| **Collaborators mocked**| `RedisService` |

**3. Test Environment**  
| Category | Details |
|------------------------|------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Input partitions:<br>- Normal IDs (non-empty)<br>- Empty IDs (`""`)<br>- Special‐character IDs<br>- Redis success vs. Redis exception |
| **Boundary-Value Analysis** | Tested empty (`""`) and typical non‐empty IDs;<br>large dataset (1000 entries) for `getChatHistory` |
| **State Verification** | Verified calls to `redisService.getAllHash` and `redisService.putHash` with correct keys;<br>validated returned list size and contents;<br>checked UUID format |

**5. Test Cases Summary**

| #   | Test Method                                     | Scenario                                              | Expected Behaviour                                                                       | Status |
| --- | ----------------------------------------------- | ----------------------------------------------------- | ---------------------------------------------------------------------------------------- | ------ |
| 1   | `testGetChatHistoryWithRedisException`          | Redis throws RuntimeException in `getAllHash`         | `getChatHistory` propagates the same exception                                           | Passed |
| 2   | `testGetChatHistoryWithEmptyStringParameters`   | `roomId = ""`, `channelId = ""`                       | Calls `getAllHash` with key `room::channel:`; returns list of values                     | Passed |
| 3   | `testGetChatHistoryWithSpecialCharacters`       | IDs contain special characters                        | Calls `getAllHash` with correctly encoded key; returns history                           | Passed |
| 4   | `testGetChatHistoryWithLargeDataSet`            | Redis returns 1000 entries                            | `getChatHistory` returns list of size 1000                                               | Passed |
| 5   | `testGetChatHistorySingleMessage`               | Redis returns exactly one entry                       | Returned list size = 1; content matches single message                                   | Passed |
| 6   | `testStoreChatHistoryWithRedisException`        | Redis throws RuntimeException in `putHash`            | `storeChatHistory` propagates the same exception                                         | Passed |
| 7   | `testStoreChatHistoryWithEmptyStringParameters` | `roomId = ""`, `channelId = ""` on `storeChatHistory` | Invokes `putHash` with key `room::channel:`, any UUID, and the message                   | Passed |
| 8   | `testStoreChatHistorySingleMessage`             | Normal `storeChatHistory` call                        | Captures key `room:room1:channel:channel1`, valid UUID format, and same `ChatMessageDto` | Passed |

**6. Execution Results**

| Metric        | Value  |
| ------------- | ------ |
| Total tests   | **8**  |
| Passed        | **8**  |
| Failed        | 0      |
| Total time    | 794 ms |
| JVM exit code | 0      |

**Run Screenshot**

![ChatServiceImplTest](https://github.com/user-attachments/assets/41b32cb9-00ff-4f56-8ff1-5b532b2effaf)

**7. Analysis & Observations**

- **Equivalence Classes**: Covered non‐empty, empty, and special‐character IDs; verified both happy‐path and Redis‐error path.
- **Boundary Values**: Empty strings (`""`), large collection (1000 entries).
- **State Verification**: Confirmed correct construction of Redis key, invocation count, and handling of returned map values.
- **UUID Validation**: Ensured `storeChatHistory` generates a valid UUID for each entry.

**8. Conclusion**  
The `ChatServiceImplTest` suite thoroughly exercises `getChatHistory` and `storeChatHistory` across normal, boundary, and error scenarios. It aligns with equivalence‐class and boundary‐value testing techniques, providing comprehensive coverage for the chat‐history functionality.

---

### ChooseObjectivesTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**  
This report documents the **14** unit tests in **`ChooseObjectivesTest`**, which verify the behavior of `RoomController`'s objective‐management endpoints under valid, invalid, boundary and error conditions.

**2. Test Scope & Object**  
| Item | Description |
|-------------------------|--------------------------------------------------------------------------------------|
| **Class under test** | `com.example.des.controller.RoomController` |
| **Methods exercised** | `handleAddObjective(...)`, `handleRemoveObjective(...)` |
| **Collaborators mocked**| `GameServiceImpl`, `RoomService`, `SimpMessagingTemplate` |

**3. Test Environment**  
| Category | Details |
|------------------------|------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs partitioned into:<br>- Valid vs. invalid room IDs<br>- Valid vs. invalid role names<br>- Existing vs. non-existing objectives |
| **Boundary-Value Analysis** | Checked empty (`""`), maximum length (1000 chars), and just-over-limit (1001 chars) for objective content;<br>list size full vs. almost-full |
| **State Verification** | Assertions on the two `convertAndSend()` calls (private reply + broadcast);<br>exception types and messages for invalid/error scenarios |

**5. Test Cases Summary**

| #   | Test Method                              | Scenario                                                 | Expected Behaviour                                                            | Status |
| --- | ---------------------------------------- | -------------------------------------------------------- | ----------------------------------------------------------------------------- | ------ |
| 1   | `testAddObjective`                       | Valid room & role, normal objective                      | Two messages sent: private OK "objective"; broadcast "add objective"          | Passed |
| 2   | `testRemoveObjective`                    | Valid room & role, existing objective                    | Two messages sent: private OK "objective"; broadcast "remove objective"       | Passed |
| 3   | `testAddObjectiveWithInvalidRoomId`      | Add with non-existent room                               | One private reply: NOT_FOUND "objective"                                      | Passed |
| 4   | `testRemoveObjectiveWithInvalidRoomId`   | Remove with non-existent room                            | One private reply: NOT_FOUND "objective"                                      | Passed |
| 5   | `testAddObjectiveWithInvalidRoleName`    | Add with invalid role name                               | One private reply: NOT_FOUND "objective"                                      | Passed |
| 6   | `testRemoveObjectiveWithInvalidRoleName` | Remove with invalid role name                            | One private reply: NOT_FOUND "objective"                                      | Passed |
| 7   | `testRemoveNonExistingObjective`         | Remove objective that doesn't exist                      | Throws `OperationNotAllowedException("Objective does not exist")`             | Passed |
| 8   | `testAddEmptyObjective`                  | Add with empty string                                    | Throws `IllegalArgumentException("Objective content cannot be empty")`        | Passed |
| 9   | `testAddTooLongObjective`                | Add with 1001-char string                                | Throws `IllegalArgumentException("Objective content too long")`               | Passed |
| 10  | `testAddObjectiveWhenListIsFull`         | Add when list full                                       | Throws `OperationNotAllowedException("Maximum number of objectives reached")` | Passed |
| 11  | `testServiceException`                   | Underlying service throws `RuntimeException`             | Propagates `RuntimeException("Service error")`                                | Passed |
| 12  | `testAddDuplicateObjective`              | Add duplicate objective                                  | Throws `OperationNotAllowedException("Objective already exists")`             | Passed |
| 13  | `testAddMaxLengthObjective`              | Add with exactly 1000-char string (upper boundary valid) | Two messages sent: private OK "objective"; broadcast "add objective"          | Passed |
| 14  | `testAddObjectiveWhenListIsAlmostFull`   | Add when list has one slot left (4 of 5 used)            | Two messages sent: private OK "objective"; broadcast "add objective"          | Passed |

**6. Execution Results**

| Metric        | Value   |
| ------------- | ------- |
| Total tests   | **14**  |
| Passed        | **14**  |
| Failed        | 0       |
| Total time    | 1024 ms |
| JVM exit code | 0       |

**Run Screenshot**

![ChooseObjectivesTest](https://github.com/user-attachments/assets/72a12829-70bd-4ea7-9e8e-5bb0d146d9f0)

**7. Analysis & Observations**

- **Equivalence Classes**: All valid/invalid room IDs and role names; existing/non-existing objectives; service success vs. failure.
- **Boundary Values**: Empty (`""`), exactly max length (1000 chars), just over max (1001 chars); list full vs. almost full.
- **State Verification**: Verified two distinct publish calls for each successful path; correct HTTP status codes and payload types.
- **Error Handling**: Mapped service exceptions to controller exceptions/propagation correctly.

**8. Conclusion**  
The `ChooseObjectivesTest` suite fully exercises every relevant scenario—valid, invalid, boundary, and error paths—according to equivalence-class partitioning and boundary-value analysis. It achieves comprehensive coverage for the objective-management features in `RoomController`.

---

### Dice Module – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-27

**1. Purpose**  
This document summarises the unit tests written for the **Dice** utility class and details the test design techniques, tools, environment, execution results, and key observations.

**2. Test Scope & Object**  
| Item | Description |
|------|-------------|
| **Class under test** | `Dice` |
| **Method tested** | `List<Integer> returnRandomNumbers(int numOfDice)` |
| **Responsibility** | Generate _N_ pseudo-random integers in **[1 … 6]** |

**3. Test Environment**  
| Category | Details |
|----------|---------|
| **Language / SDK** | Java 17 (Amazon Corretto 17.0.11) |
| **Build Tool** | Maven 3.9.7 – Surefire plugin 3.2.5 |
| **Unit-Test Framework** | **JUnit 5** (Jupiter API 5.10.2) |
| **IDE & Runner** | IntelliJ IDEA 2025.1 (JUnit runner) |
| **OS** | **macOS Sequoia 15.4.1** |

**4. Test Design Techniques**  
| Technique | Application |
|-----------|-------------|
| **Equivalence Partitioning** | Input divided into three classes:<br>1. _Valid_ `numOfDice > 0`<br>2. _Boundary_ `numOfDice = 0`<br>3. _Invalid_ `numOfDice < 0` |
| **Boundary-Value Analysis** | Checked that the method returns an empty list for the lower boundary (0) and handles negative values safely. |
| **State Verification** | Assertions confirm list size, value range, and emptiness where appropriate. |

**5. Test Cases Summary**  
| # | Test Method | Input (`numOfDice`) | Expected Behaviour | Status |
|---|-------------|--------------------|--------------------|--------|
| TC-1 | `testReturnRandomNumbers` | 5 | List length = 5; each value ∈ [1, 6] | ✔ Passed |
| TC-2 | `testReturnRandomNumbersWithZeroDice` | 0 | Empty list | ✔ Passed |
| TC-3 | `testReturnRandomNumbersWithNegativeDice` | −3 | Empty list | ✔ Passed |

**6. Execution Results**  
_Command:_ `mvn test` (triggered via IntelliJ runner)
| Metric | Value |
|--------|-------|
| Total tests | **3** |
| Passed | **3** |
| Failed | 0 |
| Skipped | 0 |
| Total time | 18 ms |
| JVM exit code | 0 |

**Run Screenshot**

<img width="1285" alt="DiceTest" src="https://github.com/user-attachments/assets/029eb2e3-15c6-4543-92cf-40505a535a03" />

**7. Analysis & Observations**

1. **Functional correctness** – The method behaves correctly across all tested partitions.
2. **Robustness** – Invalid and boundary inputs are handled gracefully without exceptions.
3. **Maintainability** – Tests are isolated, deterministic, and run in <20 ms, making them suitable for CI pipelines.

**8. Conclusions**  
The current unit tests give high confidence that `returnRandomNumbers` meets its specification for normal, boundary, and invalid inputs. The Dice module is **test-complete** for functional requirements at the unit level.

---

### GameServiceTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-28

**1. Purpose**  
This report documents the 10 unit tests in **`GameServiceTest`**, covering game lifecycle management, turn progression, voting state checks, synchronization data assembly, and concurrent access for `GameServiceImpl`.

**2. Test Scope & Object**  
| Item | Description |
|-----------------------|-----------------------------------------------------------------------------------------------|
| **Class under test** | `com.example.des.services.impl.GameServiceImpl` |
| **Public methods** | `addGame`/`getGameContext`/`removeGame`, `isValidGame`, `finishTurn`, `getCurrentTurnStatus`,<br>`checkOperationIsValid`, `isVoting`, `voteFinished`, `getSynData`, `validNegotiation` |
| **Collaborators mocked** | `ActionService`, `ChatService`, `TimerBuilder` |

**3. Test Environment**  
| Category | Details |
|---------------------|--------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| - _Valid_ vs. _non-existent_ room IDs<br>- _Valid_ vs. _invalid_ user names in `getSynData`<br>- _Correct_ vs. _incorrect_ phase codes |
| **Boundary-Value Analysis** | - Turn status transitions: `FREE_ARGUMENTS` vs. other values<br>- Voting phase boundaries: `currentRound = rounds+1` vs. `+2` |
| **State Verification** | - Verify side-effects on `Game` (turnStatus, currentRound) via assertions<br>- `verify(...)` calls on `ActionService.storeAction` and `TimerBuilder` |

**5. Test Cases Summary**

| #   | Test Method                  | Scenario                                                        | Expected Behaviour                                                                                             | Status |
| --- | ---------------------------- | --------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- | ------ |
| 1   | `testIsValidGame`            | Game added vs. not added                                        | `true` for existing room; `false` otherwise                                                                    | Passed |
| 2   | `testFinishTurn`             | Valid room in `FREE_ARGUMENTS` status                           | Returns `true`; `turnStatus` advances to `ACTION_FORMATION`; mocks `storeAction` & `setActionTimer`            | Passed |
| 3   | `testFinishTurnGameNotFound` | `finishTurn` with non-existent room                             | Throws `Exception("Game not found for room: ...")`                                                             | Passed |
| 4   | `testGetCurrentTurnStatus`   | Current status for existing vs. non-existent room               | Returns actual `turnStatus`; `-1` for missing room                                                             | Passed |
| 5   | `testCheckOperationIsValid`  | Expected status matches vs. does not match                      | Returns `true` when equal; `false` otherwise                                                                   | Passed |
| 6   | `testIsVoting`               | `currentRound` below, at, and beyond voting threshold           | `false` initially; `true` when `currentRound == rounds+1`; missing room throws `GameNotFoundException`         | Passed |
| 7   | `testVoteFinished`           | `currentRound` below and beyond voting-finished threshold       | `false` initially; `true` when `currentRound >= rounds+2`; missing room throws `GameNotFoundException`         | Passed |
| 8   | `testGetSynData`             | Valid vs. unknown user vs. unknown room                         | Returns populated `SynDataDto`; unknown user → `UserNotFoundException`; missing room → `GameNotFoundException` | Passed |
| 9   | `testValidNegotiation`       | `currentNegotiatingTarget` matching vs. not matching vs. `null` | Returns `true` if DTO target equals game's target; `false` otherwise                                           | Passed |
| 10  | `testConcurrentAddGame`      | Multiple threads calling `addGame` concurrently                 | Final game context is non-null; settings reflect one of the added games                                        | Passed |

**6. Execution Results**

| Metric        | Value  |
| ------------- | ------ |
| Total tests   | **10** |
| Passed        | **10** |
| Failed        | 0      |
| Total time    | 717 ms |
| JVM exit code | 0      |

**Run Screenshot**  
![GameServiceTest](https://github.com/user-attachments/assets/50d5f2ca-f35a-4b01-b283-3143ac6ab0fb)

**7. Analysis & Observations**

- **Coverage**
  - All valid and invalid room IDs, user-not-found and game-not-found branches are tested.
  - Turn progression and phase checks span the key boundary values (`FREE_ARGUMENTS` → `ACTION_FORMATION`; voting thresholds).
- **Concurrency**
  - `addGame` under concurrent threads is validated for thread-safe behavior via `ConcurrentHashMap`.

**8. Conclusion**  
The `GameServiceTest` suite thoroughly exercises all **actively used** paths in `GameServiceImpl` according to equivalence-class partitioning and boundary-value analysis.

---

### JoinRoomTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**  
This report documents the **17** unit tests in **`JoinRoomTest`**, which verify `RoomController`'s **handleJoin** and **handleChooseRole** methods under success, error, boundary, and concurrency scenarios. It also shows the **2** initial failures and how they were resolved.

**2. Test Scope & Object**  
| Item | Description |
|-------------------------|--------------------------------------------------------------------------------------------------|
| **Class under test** | `com.example.des.controller.RoomController` |
| **Methods exercised** | - `handleJoin(JoinPlayerDto, roomId, replyTo)`<br>- `handleChooseRole(ChooseRoleDto, roomId, replyTo)`|
| **Collaborators mocked**| `GameService`, `RoomService`, `SimpMessagingTemplate`, `StompMessageUtil` |

**3. Test Environment**  
| Category | Details |
|------------------------|------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **Spring Test** | MockMvc standalone setup |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|----------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – **Room existence**: exists / not exists<br>– **Username**: valid / "Facilitator" / `null` / `""`<br>– **Capacity**: full / not full<br>– **Player duplicate**: exists / not |
| **Boundary-Value Analysis** | – **Username**: `null` vs. empty string<br>– **Slot number**: valid vs. occupied |
| **Concurrency Testing** | – Multiple threads invoke `handleJoin` concurrently<br>– Multiple threads invoke `handleChooseRole` concurrently |
| **Exception Testing** | – Invalid room → `NOT_FOUND`<br>– Bad request (duplicate name, invalid slot, null/empty username) → `BAD_REQUEST`<br>– Full room → `SERVICE_UNAVAILABLE` |

**5. Test Cases Summary**

**5.1 `handleJoin` (8 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|-----------------------------------|-------------------------------------------|------------------------------------------------------------------------------------------------------------------|--------|
| 1 | `testJoinRoomSuccessfully` | Valid join | Two messages: private `OK/join`, broadcast `/topic/room/room123 OK/join`; player added | Passed |
| 2 | `testJoinRoomWithWrongRoomId` | Room does not exist | Single private `NOT_FOUND/join` | Passed |
| 3 | `testJoinRoomWithExistingPlayerName` | Duplicate name | Single private `BAD_REQUEST/join` | Passed |
| 4 | `testJoinRoomWithFullRoom` | Room is full | Single private `SERVICE_UNAVAILABLE/join` | Passed |
| 5 | `testJoinRoomWithFacilitatorName` | Username = "Facilitator" | `stompMessageUtil.replyErr(..., BAD_REQUEST, "join", "Your name cannot be 'Facilitator'")`; no add | Passed |
| 6 | `testJoinRoomWithNullUsername` | Username = `null` | `replyErr(..., BAD_REQUEST, "join", "Username cannot be null or empty")`; no add | **Failed → Fixed** |
| 7 | `testJoinRoomWithEmptyUsername` | Username = `""` | `replyErr(..., BAD_REQUEST, "join", "Username cannot be null or empty")`; no add | **Failed → Fixed** |
| 8 | `testConcurrentJoinRoom` | 5 threads join concurrently | 5 players added; 10 messages sent | Passed |

**5.2 `handleChooseRole` (9 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|-------------------------------------|---------------------------------------|---------------------------------------------------------------------------------------|--------|
| 1 | `testChooseRoleSuccessfully` | Valid choose role | Two messages: private `OK/choose role`, broadcast `/topic/room/room123 OK/choose role` | Passed |
| 2 | `testChooseRoleWithWrongRoomId` | Room does not exist | Single private `NOT_FOUND/choose role` | Passed |
| 3 | `testChooseRoleWithoutPlayerName` | `username = null` | Private `BAD_REQUEST/choose role` | Passed |
| 4 | `testChooseRoleWithoutRoleName` | `roleName = null` | Private `BAD_REQUEST/choose role` | Passed |
| 5 | `testChooseRoleWithEmptyUsername` | `username = ""` | Private `BAD_REQUEST/choose role` | Passed |
| 6 | `testChooseRoleWithEmptyRoleName` | `roleName = ""` | Private `BAD_REQUEST/choose role` | Passed |
| 7 | `testChooseRoleWithInvalidSlot` | Slot occupied | Private `BAD_REQUEST/choose role` | Passed |
| 8 | `testChooseRoleWithNonExistentRole` | Role not in room | Private `BAD_REQUEST/choose role` | Passed |
| 9 | `testConcurrentChooseRole` | 5 threads choose roles concurrently | 5 assignments; 10 messages sent | Passed |

**6. Execution Results & Iteration**

**Initial Run**  
| Metric | Value |
|----------------|------------------------------|
| Total tests | 17 |
| Passed | 15 |
| Failed | 2 |
| Total time | 1696 ms |
| JVM exit code | 255 |
| **Failed cases** | `testJoinRoomWithNullUsername`<br>`testJoinRoomWithEmptyUsername` |
| **Failure reason** | NPE in `equalsIgnoreCase` and missing null/empty check |

**Failure Screenshot**

![JoinRoomTest-failure](https://github.com/user-attachments/assets/bd34099b-1bda-48fe-8d25-489c336b271e)

**Fix Applied**  
Added at the top of `handleJoin(...)` in **`RoomController`**:

```java
// check if user name is Null or Empty
if (joinPlayer.getUsername() == null || joinPlayer.getUsername().trim().isEmpty()) {
    stompMessageUtil.replyErr(
        replyTo,
        HttpStatus.BAD_REQUEST,
        "join",
        "Username cannot be null or empty"
    );
    return;
}
```

**After Fix**
| Metric | Value |
|----------------|------------------------------|
| Total tests | 17 |
| Passed | 17 |
| Failed | 0 |
| Total time | 1648 ms |
| JVM exit code | 0 |

**Success Screenshot**

![JoinRoomTest-success](https://github.com/user-attachments/assets/b1c2836d-32cb-4de5-bb9f-06faa8ac3967)

**7. Analysis & Observations**

- **Null/Empty Username**: Now explicitly handled, avoiding NPE and providing clear error.
- **Equivalence Coverage**: All critical partitions—room existence, name validity (including boundary null/empty), capacity, duplicates—are tested.
- **Concurrency**: Verified thread‐safe behavior for both joining and role‐choosing flows.
- **Completeness**: Total of 17 tests matches actual test count.

**8. Conclusion**  
After this iteration, **`JoinRoomTest`** fully exercises `RoomController`'s join‐room and choose‐role paths, including error, boundary, and concurrency cases, per equivalence‐class and boundary‐value analysis. The suite is now robust and ready for CI/CD.

---

### RedisServiceMockTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

**1. Purpose**  
This report documents the **5** mock-based unit tests in **`RedisServiceMockTest`**, focusing on `RedisService`’s error handling (connection failures, JSON exceptions) and counter-increment logic, without any real Redis dependency.

**2. Test Scope & Object**  
| Item | Description |
|------------------------|------------------------------------------------------------------------------------------------------|
| **Test class** | `com.example.des.RedisServiceMockTest` |
| **Class under test** | `com.example.des.util.RedisService` |
| **Mock collaborators** | `StringRedisTemplate`, its `ValueOperations<String,String>`, `HashOperations<String,Object,Object>` |

**3. Test Environment**  
| Category | Details |
|---------------------|-----------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **Spring Boot** | 3.3.4 (`@SpringBootTest` for context) |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|--------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – _Connection failure_ scenario<br>– _Missing hash field_<br>– _JSON processing errors_ |
| **Boundary-Value Analysis** | – Counter values: 1 then 2 (simulated increment responses) |
| **State Verification** | – `assertThrows` for exceptions<br>– `verify(...)` for correct `increment` invocations |

**5. Test Cases Summary**

**5.1 Test Methods**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|-----------------------------------|--------------------------------------------------|----------------------------------------------------------|--------|
| 1 | `testRedisConnectionFailure` | `opsForValue().increment()` throws exception | Propagates `RedisConnectionFailureException` | Passed |
| 2 | `testGetNonExistentHash` | `opsForHash().get()` returns `null` | `redisService.getHash(...) == null` | Passed |
| 3 | `testJsonProcessingException` | `writeValueAsString()` throws exception | Propagates `JsonProcessingException` | Passed |
| 4 | `testJsonParseException` | Returned JSON is malformed | `readValue(...)` throws `JsonParseException` | Passed |
| 5 | `testNextRoomIdAcrossDayBoundary`| Simulate two different increment results | Two `increment()` calls, distinct IDs generated | Passed |

**6. Execution Results**  
| Metric | Value |
|---------------|-------|
| Total tests | 5 |
| Passed | 5 |
| Failed | 0 |
| Total time | 360 ms |
| Exit code | 0 |

**Run Screenshot**

![RedisServiceMockTest](https://github.com/user-attachments/assets/98142d6c-63f5-4460-8c90-efd1ecc52286)

**7. Analysis & Observations**

- **Equivalence Classes**: Covered errors from Redis, JSON logic, and missing keys.
- **Boundary Values**: Confirmed correct counter handling over a date boundary.
- **Error Flows**: All error-handling branches in `RedisService` exercised.
- **State Verification**: Validated Redis interactions via `verify(...)`.

**8. Conclusion**  
**`RedisServiceMockTest`** fully validates `RedisService`’s internal error-handling and counter logic using mocked dependencies, with complete equivalence-class and boundary-value coverage in a no-Redis environment.

---

### RedisTemplateTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-28

**1. Purpose**  
This report documents the **24** integration-style tests in **`RedisTemplateTest`**, covering JSON (de)serialization of `Player`, all Redis hash operations via `RedisService`, and `nextRoomId()` generation. It demonstrates comprehensive coverage using equivalence-class partitioning and boundary-value analysis.

**2. Test Scope & Object**  
| Item | Description |
|------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| **Test class** | `com.example.des.RedisTemplateTest` |
| **Classes under test** | `RedisService` and Jackson `ObjectMapper` when used with a real `StringRedisTemplate` |
| **Collaborators** | `StringRedisTemplate` (autowired), Spring Boot context, actual RedisService bean |

**3. Test Environment**  
| Category | Details |
|---------------------|--------------------------------------------------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Spring Boot** | 3.3.4 (with `@SpringBootTest`) |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – Valid `Player` names (normal, empty, whitespace, special, long)<br>– `name == null`<br>– Hash keys: existing vs. non-existing<br>– List args: empty, null, large |
| **Boundary-Value Analysis** | – String length: 0 / typical / 1100 (>1024)<br>– Hash size: 0 / small (1–3) / large (100)<br>– ID count: 0 / 1 / 100 / 1000<br>– Date rollover for `nextRoomId()` |
| **State Verification** | `assertEquals` on POJO fields, `assertNull`, list/map sizes, `assertTrue`/`assertFalse`, uniqueness checks of generated IDs |

**5. Test Cases Summary**

**5.1 Test Methods**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|------------------------------------------|------------------------------------------------------------|----------------------------------------------------------------|--------|
| 1 | `contextLoads` | `Player("noah")` round-trip | Name=="noah", `isLeader==false`, `getRole()==null` | Passed |
| 2 | `testBasicNextRoomId` | Single `nextRoomId()` call | Non-null, non-empty | Passed |
| 3 | `testComplexPlayerSerialization` | Fully populated `Player` | Fields preserved | Passed |
| 4 | `testNullValueHandling` | `Player(name=null)` | `getName()==null` | Passed |
| 5 | `testEmptyStringHandling` | `Player(name="")` | `getName().equals("")` | Passed |
| 6 | `testWhitespaceStringHandling` | `Player(name="   ")` | `getName().equals("   ")` | Passed |
| 7 | `testSpecialCharactersHandling` | Special-character name | Exact match | Passed |
| 8 | `testVeryLongStringHandling` | Name length = 1100 | Preserved length | Passed |
| 9 | `testPutAndGetHash` | `putHash` / `getHash` with `Player` | JSON stored/retrieved | Passed |
| 10 | `testPutHashWithPrimitives` | `putHash` / `getHash` with int/double/boolean | Values parsed correctly | Passed |
| 11 | `testPutHashWithNestedObjects` | `putHash` / `getHash` with nested `Map<String,Object>` | Nested fields preserved | Passed |
| 12 | `testGetHashNonExistentKey` | `getHash` missing field | Returns `null` | Passed |
| 13 | `testGetMultiHash` | `getMultiHash` with some missing keys | List size == keys, missing→`null` | Passed |
| 14 | `testGetMultiHashAllNonExistent` | All keys missing | All entries `null` | Passed |
| 15 | `testGetMultiHashEmptyList` | Empty key list | Returns empty list | Passed |
| 16 | `testGetMultiHashNullList` | `getMultiHash(null)` | Throws `NullPointerException` | Passed |
| 17 | `testGetMultiHashLargeList` | 100-element key list | All values present | Passed |
| 18 | `testGetAllHash` | `getAllHash` two entries | Map size = 2 | Passed |
| 19 | `testGetAllHashEmpty` | `getAllHash` on missing hash | Returns empty map | Passed |
| 20 | `testGetAllHashClean` | `getAllHashClean` removes quotes | Clean values | Passed |
| 21 | `testGetAllHashCleanWithNestedJSON` | Clean nested JSON entries | Non-null string | Passed |
| 22 | `testGetAllHashCleanWithBooleanAndArray` | Clean boolean & array | String representations present | Passed |
| 23 | `testNextRoomIdUniqueness` | 100 calls to `nextRoomId()` | All IDs unique | Passed |
| 24 | `testNextRoomIdBoundary` | 1000 consecutive calls | Exactly 1000 unique IDs | Passed |

**6. Execution Results**  
| Metric | Value |
|---------------|----------|
| Total tests | 24 |
| Passed | 24 |
| Failed | 0 |
| Exit code | 0 |

**Run Screenshot**

![RedisTemplateTest](https://github.com/user-attachments/assets/c356255b-8016-42e2-a0eb-114e20c9e868)

**7. Analysis & Observations**

- **Equivalence Classes**: Covered every variant of `Player.name`, hash-field existence/absence, list shapes, and ID counts.
- **Boundary Values**: String lengths at 0/typical/1100, hash sizes at 0/2, multi-get sizes at 0/100, ID counts at 1/1000, date rollover tested.
- **Error Flows**: `NullPointerException` for null list, `null` returns for missing entries.
- **State Verification**: All assertions confirm correct JSON mapping, map/list sizes, and uniqueness.

**8. Conclusion**  
**`RedisTemplateTest`** achieves comprehensive coverage by equivalence-class partitioning and boundary-value analysis, validating `RedisService`’s real-world behavior and `Player` serialization under both normal and edge conditions.

---

### RoleHolder – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-28

**1. Purpose**  
This report documents the **13** unit tests for the **`RoleHolder`** class, covering all CRUD operations and boundary conditions to ensure complete functional correctness.

**2. Test Scope & Object**  
| Item | Description |
|-----------------------|----------------------------------------------------|
| **Class under test** | `com.example.des.util.RoleHolder` |
| **Public methods** | `RoleHolder()`, `addRole`, `getRole`, `removeRole`, `hasRole` |
| **Collaborators** | None (uses only `Role` and internal `roleMap`) |

**3. Test Environment**  
| Category | Details |
|---------------------|----------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs divided into:<br>1. _Null_ arguments<br>2. _Existing_ keys<br>3. _Non-existing_ keys |
| **Boundary-Value Analysis** | Map size boundaries:<br>- _Initial size = 7_<br>- _After clear = 0_<br>- _After add = 1_ |
| **State Verification** | Assertions on `roleMap.size()`, return values of `getRole`, `removeRole`, `hasRole`, and correct exceptions for null inputs |

**5. Test Cases Summary**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|---------------------------------------|----------------------------------------------------|---------------------------------------------------------------------------|--------|
| 1 | `testInitialiseRoleHolderWithDefaultRole` | Default constructor initializes 7 predefined roles | `roleMap.size() == 7` and each default role name returns non-null `Role` | Passed |
| 2 | `testAddNullRole` | `addRole(null)` | Throws `NullPointerException` | Passed |
| 3 | `testAddNewRole` | Add a new role with unique name | `roleMap.get(name)` returns the added `Role` | Passed |
| 4 | `testAddRoleWithExistingRoleName` | Add a role whose name matches an existing key | Existing entry is overwritten by the new `Role` | Passed |
| 5 | `testGetRoleWithNullName` | `getRole(null)` | Throws `NullPointerException` | Passed |
| 6 | `testRetrieveRole` | Retrieve a previously added role | Returns the correct `Role` | Passed |
| 7 | `testRetrieveANonExistentRole` | Retrieve a role that was never added | Returns `null` | Passed |
| 8 | `testRemoveRoleWithNullName` | `removeRole(null)` | Throws `NullPointerException` | Passed |
| 9 | `testRemoveRole` | Remove an existing role | Returns removed `Role`; subsequent `getRole(name)` returns `null` | Passed |
| 10 | `testRemoveNonExistingRole` | Remove a non-existent role | Returns `null` | Passed |
| 11 | `testHasRoleWithNullName` | `hasRole(null)` | Throws `NullPointerException` | Passed |
| 12 | `testCheckExistenceOfRole` | Check existence for existing and non-existent names| `hasRole(existing) == true`, `hasRole(nonExisting) == false` | Passed |
| 13 | `testOperationsOnEmptyRoleHolder` | Clear all default roles then operate on empty map | After clear: size = 0; `getRole`/`removeRole` return `null`; `hasRole` returns `false`; can add new role | Passed |

**6. Execution Results**  
| Metric | Value |
|---------------|----------|
| Total tests | 13 |
| Passed | 13 |
| Failed | 0 |
| Skipped | 0 |
| Total time | 34 ms |
| JVM exit code | 0 |

**Run Screenshot**

![RoleHolderTest](https://github.com/user-attachments/assets/83b2c271-6b76-4a4d-a127-c66cf887476b)

**7. Analysis & Observations**

- **Equivalence Classes**: Covered null inputs, existing vs. non-existing keys, overwrite behavior.
- **Boundary Values**: Verified map size at initial (7), empty (0), and single-entry (1).
- **State Verification**: Checked correct `Role` instances returned, exceptions thrown, and map mutations (`addRole`, `removeRole`).
- **Robustness**: Null checks prevent invalid operations; map remains thread-safe via `ConcurrentHashMap`.

**8. Conclusion**  
**`RoleHolderTest`** fully exercises all methods of `RoleHolder` according to equivalence-class partitioning and boundary-value analysis. It achieves comprehensive coverage and confirms the correct handling of both normal and exceptional scenarios.

---

### VoteServiceImpl – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-28

**1. Purpose**  
This report documents the **26** unit tests for **`VoteServiceImpl`**, covering all business paths, equivalence classes, and boundary conditions across four public methods. It also shows the single initial failure and how it was fixed.

**2. Test Scope & Object**  
| Item | Description |
|------------------------|-----------------------------------------------------------------------|
| **Class under test** | `com.example.des.services.impl.VoteServiceImpl` |
| **Public methods** | `voteFor`, `finishVote`, `negotiate`, `continueNegotiation` |
| **Mock collaborators** | `GameService`, `RoomService`, `Game`, `Role`, `Room`, `RoleHolder` |

**3. Test Environment**  
| Category | Details |
|---------------------|----------------------------------|
| **Java SDK** | Amazon Corretto 17.0.11 |
| **Build Tool** | Maven 3.9.7 + Surefire 3.2.5 |
| **Test Framework** | JUnit 5.10.2 |
| **Mocking Library** | Mockito 5.10 |
| **IDE** | IntelliJ IDEA 2025.1 |
| **OS** | macOS Sequoia 15.4.1 |

**4. Test Design Techniques**  
| Technique | Application |
|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs divided into:<br>1. _Valid_ `roomId`/`roleName`/`target`<br>2. _Null/Empty_ identifiers or `target`<br>3. _Non-existing_ room or role<br>4. _Wrong phase_<br>5. _Already voted_ |
| **Boundary-Value Analysis** | Government-formation thresholds:<br>- _supportive = 10_<br>- _unsupportive = 10_<br>- _> 10_<br>Extreme vote weight (`Integer.MAX_VALUE`), negotiation tie (`agree == disagree`) |
| **State Verification** | `verify(...)` side-effects:<br>`finishVote()`, `terminateGame()`, `beginNegotiation()`, `finishNegotiation()`, `setCurrentNegotiatingTarget()` |

**5. Test Cases Summary**

**5.1 `voteFor` (11 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|--------------------------------|---------------------------------------------------|-----------------------------------------------------------------------|--------|
| 1 | `testVoteFor_Success` | Role hasn’t voted, in voting phase | Returns 0; `setVoteTarget(target)` called | Passed |
| 2 | `testVoteFor_RoleAlreadyVoted` | Role has already voted | Throws `OperationNotAllowedException("Role role1 has already voted!")` | Passed |
| 3 | `testVoteFor_RoleNotFound` | Role name invalid | Throws `RoleNotFoundException("No such role in the game: invalidRole")` | Passed |
| 4 | `testVoteFor_InvalidRoomId` | Room ID does not exist | Throws `GameNotFoundException("cannot find the game: invalidRoom")` | Passed |
| 5 | `testVoteFor_NullRoomId` | `roomId == null` | Throws `GameNotFoundException("cannot find the game: null")` | Passed |
| 6 | `testVoteFor_NotInVotingPhase` | Game not in voting phase | Throws `OperationNotAllowedException("The game is not in voting phase!")` | Passed |
| 7 | `testVoteFor_DifferentVoteTypes`| Using a different `VoteEnum` value | Returns 0; `setVoteTarget(...)` called | Passed |
| 8 | `testVoteFor_NullVoteTarget` | `target == null` | **Initial: failed**<br>**Fixed**: Throws `IllegalArgumentException("Vote target cannot be null")` | Passed |
| 9 | `testVoteFor_VotesIncremented` | Role already has 3 votes | Returns 3; `setVoteTarget(target)` called | Passed |
| 10 | `testVoteFor_NullRoleName` | `roleName == null` | Throws `RoleNotFoundException("No such role in the game: null")` | Passed |
| 11 | `testVoteFor_ExtremeVoteWeight`| `role.getVotes() == Integer.MAX_VALUE` | Returns `Integer.MAX_VALUE`; `setVoteTarget(target)` called | Passed |

**5.2 `finishVote` (8 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|------------------------------------------------|------------------------------------------|-----------------------------------------------------------------|--------|
| 1 | `testFinishVote_Success` | Supportive sum 13 (>10) | Calls `game.finishVote()` | Passed |
| 2 | `testFinishVote_SupportiveEquals10` | Supportive sum = 10 | Calls `game.finishVote()` and `game.terminateGame()` | Passed |
| 3 | `testFinishVote_UnsupportiveGreaterThan10` | Unsupportive sum 11 (>10) | Calls `game.finishVote()` and `game.terminateGame()` | Passed |
| 4 | `testFinishVote_UnsupportiveEquals10` | Unsupportive sum = 10 | Calls `game.finishVote()` and `game.terminateGame()` | Passed |
| 5 | `testFinishVote_NeedNegotiation` | Supportive sum 8 (<10) | Calls `game.beginNegotiation(voteResult)` | Passed |
| 6 | `testFinishVote_NoVoteResult` | `getVoteResult() == null` | Throws `NullPointerException` | Passed |
| 7 | `testFinishVote_GameNotFound` | Game not found | Throws `GameNotFoundException("cannot find the game: room1")` | Passed |
| 8 | `testFinishVote_OperationNotAllowedWhenNotInVotingPhase` | Not in voting phase | Throws `OperationNotAllowedException("The game room1 is not in voting phase! Cannot finish voting")` | Passed |

**5.3 `negotiate` (4 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|-----------------------------|----------------------------------------|------------------------------------------------------------------------|--------|
| 1 | `testNegotiate_Success` | In negotiating phase, record intent | `role.getNegotiation().put(party, agree)` | Passed |
| 2 | `testNegotiate_GameNotFound`| Game not found | Throws `GameNotFoundException` | Passed |
| 3 | `testNegotiate_RoleNotFound`| Role not found | Throws `RoleNotFoundException` | Passed |
| 4 | `testNegotiate_NotInNegotiatingPhase` | Game not in negotiating phase | Throws `OperationNotAllowedException` | Passed |

**5.4 `continueNegotiation` (3 tests)**  
| # | Test Method | Scenario | Expected Behaviour | Status |
|----|-------------------------------------|--------------------------------------|----------------------------------------------------------------------|--------|
| 1 | `testContinueNegotiation_Success` | Agree 2 > Disagree 1 | Calls `game.finishNegotiation()` | Passed |
| 2 | `testContinueNegotiation_TieVote` | Agree 1 = Disagree 1 (tie) | Calls `game.setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT)` | Passed |
| 3 | `testContinueNegotiation_FailAndPickNext` | Agree 1 < Disagree 2 | Calls `game.setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT)` | Passed |

**6. Execution Results & Iteration**

**Initial Run**  
| Metric | Value |
|----------------|-------|
| Total tests | 26 |
| Passed | 25 |
| Failed | 1 |
| Skipped | 0 |
| Total time | 916 ms |
| Exit code | 255 |
| **Failed case**| `testVoteFor_NullVoteTarget` |
| **Reason** | no null check for `target` |

**Run Screenshot**  
![VoteServiceImplTest-failure](https://github.com/user-attachments/assets/3e6166a2-3c51-4219-a548-6ad79dc76142)

**Fix Method**  
Added at the top of `voteFor(...)`:

```java
if (target == null) {
    throw new IllegalArgumentException("Vote target cannot be null");
}
```

**After Fix**  
| Metric | Value |
|-------------|-------|
| Total tests | 26 |
| Passed | 26 |
| Failed | 0 |
| Skipped | 0 |
| Total time | 1107 ms |
| Exit code | 0 |

**After Fix Run Screenshot**

![VoteServiceImplTest-success](https://github.com/user-attachments/assets/75c31f5c-2c4d-4ca0-b9db-fd4fcc99c81f)

**7. Analysis & Observations**

- **Coverage**: All equivalence classes (valid, null/empty, non-existing, wrong phase, already voted) and boundary values (support = 10, unsupport = 10, >10, extreme vote weight, negotiation tie) are covered.
- **Exceptions**: Verified all public exception branches (`GameNotFoundException`, `RoleNotFoundException`, `OperationNotAllowedException`, `IllegalArgumentException`, `NullPointerException`).
- **Robustness**: Null-target check added improves method reliability.
- **Maintainability**: Tests use only Mockito stubs, no external dependencies—ideal for CI.

**8. Conclusion**  
**`VoteServiceImplTest`** achieves full coverage through equivalence-class and boundary-value techniques. The suite validates all core behaviors of the service and is ready for CI/CD deployment.
