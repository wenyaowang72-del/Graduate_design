# ChooseObjectivesTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose  
This report documents the **14** unit tests in **`ChooseObjectivesTest`**, which verify the behavior of `RoomController`’s objective‐management endpoints under valid, invalid, boundary and error conditions.

---

### 2. Test Scope & Object  
| Item                    | Description                                                                          |
|-------------------------|--------------------------------------------------------------------------------------|
| **Class under test**    | `com.example.des.controller.RoomController`                                          |
| **Methods exercised**   | `handleAddObjective(...)`, `handleRemoveObjective(...)`                              |
| **Collaborators mocked**| `GameServiceImpl`, `RoomService`, `SimpMessagingTemplate`                            |

---

### 3. Test Environment  
| Category               | Details                                  |
|------------------------|------------------------------------------|
| **Java SDK**           | Amazon Corretto 17.0.11                  |
| **Build Tool**         | Maven 3.9.7 + Surefire 3.2.5             |
| **Test Framework**     | JUnit 5.10.2                             |
| **Mocking Library**    | Mockito 5.10                             |
| **IDE**                | IntelliJ IDEA 2025.1                     |
| **OS**                 | macOS Sequoia 15.4.1                     |

---

### 4. Test Design Techniques  
| Technique                   | Application                                                                                                                                           |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs partitioned into:<br>- Valid vs. invalid room IDs<br>- Valid vs. invalid role names<br>- Existing vs. non-existing objectives                 |
| **Boundary-Value Analysis** | Checked empty (`""`), maximum length (1000 chars), and just-over-limit (1001 chars) for objective content;<br>list size full vs. almost-full         |
| **State Verification**      | Assertions on the two `convertAndSend()` calls (private reply + broadcast);<br>exception types and messages for invalid/error scenarios               |

---

### 5. Test Cases Summary  

| #   | Test Method                                | Scenario                                                    | Expected Behaviour                                                                                  | Status |
|-----|--------------------------------------------|-------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|--------|
| 1   | `testAddObjective`                         | Valid room & role, normal objective                        | Two messages sent: private OK “objective”; broadcast “add objective”                                 | Passed |
| 2   | `testRemoveObjective`                      | Valid room & role, existing objective                       | Two messages sent: private OK “objective”; broadcast “remove objective”                              | Passed |
| 3   | `testAddObjectiveWithInvalidRoomId`        | Add with non-existent room                                  | One private reply: NOT_FOUND “objective”                                                             | Passed |
| 4   | `testRemoveObjectiveWithInvalidRoomId`     | Remove with non-existent room                               | One private reply: NOT_FOUND “objective”                                                             | Passed |
| 5   | `testAddObjectiveWithInvalidRoleName`      | Add with invalid role name                                  | One private reply: NOT_FOUND “objective”                                                             | Passed |
| 6   | `testRemoveObjectiveWithInvalidRoleName`   | Remove with invalid role name                               | One private reply: NOT_FOUND “objective”                                                             | Passed |
| 7   | `testRemoveNonExistingObjective`           | Remove objective that doesn’t exist                          | Throws `OperationNotAllowedException("Objective does not exist")`                                    | Passed |
| 8   | `testAddEmptyObjective`                    | Add with empty string                                        | Throws `IllegalArgumentException("Objective content cannot be empty")`                               | Passed |
| 9   | `testAddTooLongObjective`                  | Add with 1001-char string                                    | Throws `IllegalArgumentException("Objective content too long")`                                      | Passed |
| 10  | `testAddObjectiveWhenListIsFull`           | Add when list full                                           | Throws `OperationNotAllowedException("Maximum number of objectives reached")`                       | Passed |
| 11  | `testServiceException`                     | Underlying service throws `RuntimeException`                 | Propagates `RuntimeException("Service error")`                                                       | Passed |
| 12  | `testAddDuplicateObjective`                | Add duplicate objective                                      | Throws `OperationNotAllowedException("Objective already exists")`                                     | Passed |
| 13  | `testAddMaxLengthObjective`                | Add with exactly 1000-char string (upper boundary valid)     | Two messages sent: private OK “objective”; broadcast “add objective”                                 | Passed |
| 14  | `testAddObjectiveWhenListIsAlmostFull`     | Add when list has one slot left (4 of 5 used)               | Two messages sent: private OK “objective”; broadcast “add objective”                                 | Passed |

---

### 6. Execution Results  

| Metric        | Value           |
|---------------|-----------------|
| Total tests   | **14**          |
| Passed        | **14**          |
| Failed        | 0               |
| Total time    | 1024 ms         |
| JVM exit code | 0               |

**Run Screenshot**  
![ChooseObjectivesTest](Results/ChooseObjectivesTest.png)

---

### 7. Analysis & Observations  
- **Equivalence Classes**: All valid/invalid room IDs and role names; existing/non-existing objectives; service success vs. failure.  
- **Boundary Values**: Empty (`""`), exactly max length (1000 chars), just over max (1001 chars); list full vs. almost full.  
- **State Verification**: Verified two distinct publish calls for each successful path; correct HTTP status codes and payload types.  
- **Error Handling**: Mapped service exceptions to controller exceptions/propagation correctly.

---

### 8. Conclusion  
The `ChooseObjectivesTest` suite fully exercises every relevant scenario—valid, invalid, boundary, and error paths—according to equivalence-class partitioning and boundary-value analysis. It achieves comprehensive coverage for the objective-management features in `RoomController`.  
