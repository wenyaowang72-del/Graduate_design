# AddFaceTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose  
This report documents the **6** unit tests in **`AddFaceTest`**, which verify the behavior of `RoleController`’s face‐adding and face‐query endpoints under various game states, input, and error conditions.

---

### 2. Test Scope & Object  
| Item                    | Description                                        |
|-------------------------|----------------------------------------------------|
| **Class under test**    | `com.example.des.controller.RoleController`        |
| **Methods exercised**   | `addFace(...)`, `getFaces(...)`                    |
| **Collaborators mocked**| `GameService`, `RoleService`, `StompMessageUtil`   |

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
| Technique                   | Application                                                                                                                                       |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Partitioned by:<br>– Game state: valid vs. invalid game ID<br>– Voting status: in‐vote, vote‐finished, normal play<br>– Role name: exists, not exists, `null` |
| **Boundary-Value Analysis** | Transitions at vote phase boundaries:<br>– Exactly when `isVoting == true`<br>– Exactly when `voteFinished == true`<br>– `roleName == null` as edge case |
| **State Verification**      | Verified correct STOMP replies/broadcasts:<br>– `replyErr` vs. `replySuc` & `broadcastToRoom` calls<br>– No service invocation when early‐exit conditions met |

---

### 5. Test Cases Summary  

| #   | Test Method                       | Scenario                                                                                                            | Expected Behaviour                                                                                                                                      | Status |
|-----|-----------------------------------|---------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| 1   | `testAddFace_GameInVotingPhase`   | Game is valid but currently in voting phase                                                                         | `replyErr(replyTo, BAD_REQUEST,"addFace","Game is already in voting phase")`; no calls to `RoleService`                                                | Passed |
| 2   | `testAddFace_GameVoteFinished`    | Game is valid, not in voting, but vote has finished                                                                | Same as test 1: error reply with “Game is already in voting phase”; no `RoleService` calls                                                             | Passed |
| 3   | `testAddFace_AddSadFace_Success`  | Valid game, normal play, adding a sad face                                                                          | `roleService.addSadFace(...)` called once; then `broadcastToRoom(roomId,"addFace",vo)` and `replySuc(replyTo,"addFace",vo.toString())`                 | Passed |
| 4   | `testAddFace_RoleNotFound`        | Valid game, normal play, adding a smile face to non‐existent role                                                   | On `RoleNotFoundException`, `replyErr(replyTo, BAD_REQUEST,"addFace", exception.getMessage())`                                                         | Passed |
| 5   | `testAddFace_NullRoleName`        | Valid game, normal play, `roleName == null` causes `IllegalArgumentException` from service                         | Caught by generic‐error branch ➔ `replyErr(replyTo, INTERNAL_SERVER_ERROR,"addFace","Unexpected error occurred.")`                                        | Passed |
| 6   | `testGetFaces_RoleNotFound`       | `GET /faces/{roomId}/{roleName}` where role not found                                                               | Returns `400 Bad Request` (via `ResponseEntity.badRequest()` in controller’s `handleError`)                                                            | Passed |

---

### 6. Execution Results  

| Metric        | Value    |
|---------------|----------|
| Total tests   | **6**    |
| Passed        | **6**    |
| Failed        | 0        |
| Total time    | 896 ms  |
| JVM exit code | 0        |

**Run Screenshot**  
![AddFaceTest](Results/AddFaceTest.png)

---

### 7. Analysis & Observations  
- **Game‐state coverage**: Tested both in‐vote and post‐vote boundaries ensure no face additions are allowed outside normal play.  
- **Role‐name partitions**: Covered valid names, non‐existent names (error path), and the `null` edge case (internal error).  
- **Service invocation**: Verified no `RoleService` calls on early‐exit conditions; correct single call on success.  
- **STOMP interactions**: Ensured the right combination of `replyErr` vs. `broadcastToRoom`+`replySuc` for each scenario.

---

### 8. Conclusion  
The `AddFaceTest` suite thoroughly exercises `RoleController`’s face‐adding and face‐retrieval logic across valid, invalid, boundary, and error partitions. The combination of equivalence‐class and boundary‐value analysis yields complete coverage for these features.  

