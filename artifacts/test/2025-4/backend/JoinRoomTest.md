# JoinRoomTest – Unit Test Report  

**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose  
This report documents the **17** unit tests in **`JoinRoomTest`**, which verify `RoomController`’s **handleJoin** and **handleChooseRole** methods under success, error, boundary, and concurrency scenarios. It also shows the **2** initial failures and how they were resolved. 

---

### 2. Test Scope & Object  
| Item                    | Description                                                                                      |
|-------------------------|--------------------------------------------------------------------------------------------------|
| **Class under test**    | `com.example.des.controller.RoomController`                                                     |
| **Methods exercised**   | - `handleJoin(JoinPlayerDto, roomId, replyTo)`<br>- `handleChooseRole(ChooseRoleDto, roomId, replyTo)`|
| **Collaborators mocked**| `GameService`, `RoomService`, `SimpMessagingTemplate`, `StompMessageUtil`                        |

---

### 3. Test Environment  
| Category               | Details                                  |
|------------------------|------------------------------------------|
| **Java SDK**           | Amazon Corretto 17.0.11                  |
| **Build Tool**         | Maven 3.9.7 + Surefire 3.2.5             |
| **Test Framework**     | JUnit 5.10.2                             |
| **Mocking Library**    | Mockito 5.10                             |
| **Spring Test**        | MockMvc standalone setup                 |
| **IDE**                | IntelliJ IDEA 2025.1                     |
| **OS**                 | macOS Sequoia 15.4.1                     |

---

### 4. Test Design Techniques  
| Technique                   | Application                                                                                                                                  |
|-----------------------------|----------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – **Room existence**: exists / not exists<br>– **Username**: valid / “Facilitator” / `null` / `""`<br>– **Capacity**: full / not full<br>– **Player duplicate**: exists / not |
| **Boundary-Value Analysis** | – **Username**: `null` vs. empty string<br>– **Slot number**: valid vs. occupied                                                              |
| **Concurrency Testing**     | – Multiple threads invoke `handleJoin` concurrently<br>– Multiple threads invoke `handleChooseRole` concurrently                              |
| **Exception Testing**       | – Invalid room → `NOT_FOUND`<br>– Bad request (duplicate name, invalid slot, null/empty username) → `BAD_REQUEST`<br>– Full room → `SERVICE_UNAVAILABLE` |

---

### 5. Test Cases Summary  

#### 5.1 `handleJoin` (8 tests)  
| #  | Test Method                       | Scenario                                  | Expected Behaviour                                                                                               | Status |
|----|-----------------------------------|-------------------------------------------|------------------------------------------------------------------------------------------------------------------|--------|
| 1  | `testJoinRoomSuccessfully`        | Valid join                               | Two messages: private `OK/join`, broadcast `/topic/room/room123 OK/join`; player added                           | Passed |
| 2  | `testJoinRoomWithWrongRoomId`     | Room does not exist                      | Single private `NOT_FOUND/join`                                                                                  | Passed |
| 3  | `testJoinRoomWithExistingPlayerName` | Duplicate name                        | Single private `BAD_REQUEST/join`                                                                                | Passed |
| 4  | `testJoinRoomWithFullRoom`        | Room is full                              | Single private `SERVICE_UNAVAILABLE/join`                                                                         | Passed |
| 5  | `testJoinRoomWithFacilitatorName` | Username = “Facilitator”                  | `stompMessageUtil.replyErr(..., BAD_REQUEST, "join", "Your name cannot be 'Facilitator'")`; no add             | Passed |
| 6  | `testJoinRoomWithNullUsername`    | Username = `null`                         | `replyErr(..., BAD_REQUEST, "join", "Username cannot be null or empty")`; no add                                | **Failed → Fixed** |
| 7  | `testJoinRoomWithEmptyUsername`   | Username = `""`                            | `replyErr(..., BAD_REQUEST, "join", "Username cannot be null or empty")`; no add                                | **Failed → Fixed** |
| 8  | `testConcurrentJoinRoom`          | 5 threads join concurrently               | 5 players added; 10 messages sent                                                                                 | Passed |

#### 5.2 `handleChooseRole` (9 tests)  
| #  | Test Method                         | Scenario                              | Expected Behaviour                                                                    | Status |
|----|-------------------------------------|---------------------------------------|---------------------------------------------------------------------------------------|--------|
| 1  | `testChooseRoleSuccessfully`        | Valid choose role                     | Two messages: private `OK/choose role`, broadcast `/topic/room/room123 OK/choose role` | Passed |
| 2  | `testChooseRoleWithWrongRoomId`     | Room does not exist                   | Single private `NOT_FOUND/choose role`                                                | Passed |
| 3  | `testChooseRoleWithoutPlayerName`   | `username = null`                      | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 4  | `testChooseRoleWithoutRoleName`     | `roleName = null`                      | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 5  | `testChooseRoleWithEmptyUsername`   | `username = ""`                        | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 6  | `testChooseRoleWithEmptyRoleName`   | `roleName = ""`                        | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 7  | `testChooseRoleWithInvalidSlot`     | Slot occupied                         | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 8  | `testChooseRoleWithNonExistentRole` | Role not in room                      | Private `BAD_REQUEST/choose role`                                                      | Passed |
| 9  | `testConcurrentChooseRole`          | 5 threads choose roles concurrently   | 5 assignments; 10 messages sent                                                        | Passed |

---

### 6. Execution Results & Iteration  

#### Initial Run  
| Metric         | Value                        |
|----------------|------------------------------|
| Total tests    | 17                           |
| Passed         | 15                           |
| Failed         | 2                            |
| Total time     | 1696 ms                      |
| JVM exit code  | 255                          |
| **Failed cases** | `testJoinRoomWithNullUsername`<br>`testJoinRoomWithEmptyUsername` |
| **Failure reason** | NPE in `equalsIgnoreCase` and missing null/empty check                   |

**Failure Screenshot**  
![Test Failure](/mnt/data/JoinRoomTest-failure.png)

#### Fix Applied  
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

#### After Fix  
| Metric         | Value                        |
|----------------|------------------------------|
| Total tests    | 17                           |
| Passed         | 17                           |
| Failed         | 0                            |
| Total time     | 1648 ms                      |
| JVM exit code  | 0                            |

**Success Screenshot**  
![Test Success](/mnt/data/JoinRoomTest-success.png)

---

### 7. Analysis & Observations  
- **Null/Empty Username**: Now explicitly handled, avoiding NPE and providing clear error.  
- **Equivalence Coverage**: All critical partitions—room existence, name validity (including boundary null/empty), capacity, duplicates—are tested.  
- **Concurrency**: Verified thread‐safe behavior for both joining and role‐choosing flows.  
- **Completeness**: Total of 17 tests matches actual test count.

---

### 8. Conclusion  
After this iteration, **`JoinRoomTest`** fully exercises `RoomController`’s join‐room and choose‐role paths, including error, boundary, and concurrency cases, per equivalence‐class and boundary‐value analysis. The suite is now robust and ready for CI/CD.
