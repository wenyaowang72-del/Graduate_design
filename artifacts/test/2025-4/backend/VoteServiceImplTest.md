
# VoteServiceImpl – Unit Test Report  

**Author:** Wenyao Wang  **Date:** 2025-04-28

### 1. Purpose  
This report documents the 26 unit tests for `VoteServiceImpl`, covering all business paths, equivalence classes, and boundary conditions across four public methods. It also shows the single initial failure and how it was fixed.

---

### 2. Test Scope & Object  
| Item                | Description                                                           |
|---------------------|-----------------------------------------------------------------------|
| **Class under test**| `com.example.des.services.impl.VoteServiceImpl`                      |
| **Public methods**  | `voteFor`, `finishVote`, `negotiate`, `continueNegotiation`           |
| **Mock collaborators** | `GameService`, `RoomService`, `Game`, `Role`, `Room`, `RoleHolder` |

---

### 3. Test Environment  
| Category            | Details                          |
|---------------------|----------------------------------|
| **Java SDK**        | Amazon Corretto 17.0.11          |
| **Build Tool**      | Maven 3.9.7 + Surefire 3.2.5     |
| **Test Framework**  | JUnit 5.10.2                     |
| **Mocking Library** | Mockito 5.10                      |
| **IDE**             | IntelliJ IDEA 2025.1             |
| **OS**              | macOS Sequoia 15.4.1             |

---

### 4. Test Design Techniques  
| Technique                   | Application                                                                                                                                               |
|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs divided into:<br>1. *Valid* `roomId`/`roleName`/`target`<br>2. *Null/Empty* identifiers or `target`<br>3. *Non-existing* room or role<br>4. *Wrong phase*<br>5. *Already voted* |
| **Boundary-Value Analysis** | Government-formation thresholds:<br>- *supportive = 10*<br>- *unsupportive = 10*<br>- *> 10*<br>Extreme vote weight (`Integer.MAX_VALUE`), negotiation tie (`agree == disagree`)      |
| **State Verification**      | `verify(...)` side-effects:<br>`finishVote()`, `terminateGame()`, `beginNegotiation()`, `finishNegotiation()`, `setCurrentNegotiatingTarget()`                                                |

---

### 5. Test Cases Summary  

#### 5.1 `voteFor` (11 tests)  
| #  | Test Method                    | Scenario                                          | Expected Behaviour                                                    | Status |
|----|--------------------------------|---------------------------------------------------|-----------------------------------------------------------------------|--------|
| 1  | `testVoteFor_Success`          | Role hasn’t voted, in voting phase                | Returns 0; `setVoteTarget(target)` called                             | Passed |
| 2  | `testVoteFor_RoleAlreadyVoted` | Role has already voted                            | Throws `OperationNotAllowedException("Role role1 has already voted!")` | Passed |
| 3  | `testVoteFor_RoleNotFound`     | Role name invalid                                 | Throws `RoleNotFoundException("No such role in the game: invalidRole")` | Passed |
| 4  | `testVoteFor_InvalidRoomId`    | Room ID does not exist                            | Throws `GameNotFoundException("cannot find the game: invalidRoom")`    | Passed |
| 5  | `testVoteFor_NullRoomId`       | `roomId == null`                                  | Throws `GameNotFoundException("cannot find the game: null")`           | Passed |
| 6  | `testVoteFor_NotInVotingPhase` | Game not in voting phase                          | Throws `OperationNotAllowedException("The game is not in voting phase!")` | Passed |
| 7  | `testVoteFor_DifferentVoteTypes`| Using a different `VoteEnum` value                | Returns 0; `setVoteTarget(...)` called                                | Passed |
| 8  | `testVoteFor_NullVoteTarget`   | `target == null`                                  | **Initial: failed**<br>**Fixed**: Throws `IllegalArgumentException("Vote target cannot be null")` | Passed |
| 9  | `testVoteFor_VotesIncremented`  | Role already has 3 votes                          | Returns 3; `setVoteTarget(target)` called                             | Passed |
| 10 | `testVoteFor_NullRoleName`     | `roleName == null`                                | Throws `RoleNotFoundException("No such role in the game: null")`       | Passed |
| 11 | `testVoteFor_ExtremeVoteWeight`| `role.getVotes() == Integer.MAX_VALUE`            | Returns `Integer.MAX_VALUE`; `setVoteTarget(target)` called            | Passed |

#### 5.2 `finishVote` (8 tests)  
| #  | Test Method                                    | Scenario                                 | Expected Behaviour                                              | Status |
|----|------------------------------------------------|------------------------------------------|-----------------------------------------------------------------|--------|
| 1  | `testFinishVote_Success`                       | Supportive sum 13 (>10)                  | Calls `game.finishVote()`                                       | Passed |
| 2  | `testFinishVote_SupportiveEquals10`            | Supportive sum = 10                      | Calls `game.finishVote()` and `game.terminateGame()`           | Passed |
| 3  | `testFinishVote_UnsupportiveGreaterThan10`     | Unsupportive sum 11 (>10)                | Calls `game.finishVote()` and `game.terminateGame()`           | Passed |
| 4  | `testFinishVote_UnsupportiveEquals10`          | Unsupportive sum = 10                    | Calls `game.finishVote()` and `game.terminateGame()`           | Passed |
| 5  | `testFinishVote_NeedNegotiation`               | Supportive sum 8 (<10)                   | Calls `game.beginNegotiation(voteResult)`                      | Passed |
| 6  | `testFinishVote_NoVoteResult`                  | `getVoteResult() == null`                | Throws `NullPointerException`                                   | Passed |
| 7  | `testFinishVote_GameNotFound`                  | Game not found                           | Throws `GameNotFoundException("cannot find the game: room1")`   | Passed |
| 8  | `testFinishVote_OperationNotAllowedWhenNotInVotingPhase` | Not in voting phase        | Throws `OperationNotAllowedException("The game room1 is not in voting phase! Cannot finish voting")` | Passed |

#### 5.3 `negotiate` (4 tests)  
| #  | Test Method                 | Scenario                               | Expected Behaviour                                                     | Status |
|----|-----------------------------|----------------------------------------|------------------------------------------------------------------------|--------|
| 1  | `testNegotiate_Success`     | In negotiating phase, record intent    | `role.getNegotiation().put(party, agree)`                              | Passed |
| 2  | `testNegotiate_GameNotFound`| Game not found                         | Throws `GameNotFoundException`                                         | Passed |
| 3  | `testNegotiate_RoleNotFound`| Role not found                         | Throws `RoleNotFoundException`                                         | Passed |
| 4  | `testNegotiate_NotInNegotiatingPhase` | Game not in negotiating phase | Throws `OperationNotAllowedException`                                  | Passed |

#### 5.4 `continueNegotiation` (3 tests)  
| #  | Test Method                         | Scenario                             | Expected Behaviour                                                   | Status |
|----|-------------------------------------|--------------------------------------|----------------------------------------------------------------------|--------|
| 1  | `testContinueNegotiation_Success`   | Agree 2 > Disagree 1                 | Calls `game.finishNegotiation()`                                     | Passed |
| 2  | `testContinueNegotiation_TieVote`   | Agree 1 = Disagree 1 (tie)           | Calls `game.setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT)` | Passed |
| 3  | `testContinueNegotiation_FailAndPickNext` | Agree 1 < Disagree 2        | Calls `game.setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT)` | Passed |

---

### 6. Execution Results & Iteration  

#### Initial Run  
| Metric | Value |
|--------|-------|
| Total tests: |26  |
| Passed: |25 | 
| Failed: |1  |
| Skipped | 0 |
| Total time | 916 ms |
| Exit code: |255 | 
| **Failed case:** |`testVoteFor_NullVoteTarget`|
| **Failed Reason:** |no null check for `target`|
  
**Run Screenshot**  
![Test Failure](Results/VoteServiceImplTest-failure.png)  

**Fix Method**  
Added at the top of `voteFor(...)`:
```java
if (target == null) {
    throw new IllegalArgumentException("Vote target cannot be null");
}
```

#### After Fix
| Metric | Value |
|--------|-------|
| Total tests: |26  |
| Passed: |26  |
| Failed:| 0  |
| Skipped | 0 |
| Total time | 1107 ms |
| Exit code:| 0  |


**After Fix Run Screenshot**  
![Test Success](Results/VoteServiceImplTest-success.png)  

---

### 7. Analysis & Observations  
- **Coverage**: All equivalence classes (valid, null/empty, non-existing, wrong phase, already voted) and boundary values (support = 10, unsupport = 10, >10, extreme vote weight, negotiation tie) are covered.  
- **Exceptions**: Verified all public exception branches (`GameNotFoundException`, `RoleNotFoundException`, `OperationNotAllowedException`, `IllegalArgumentException`, `NullPointerException`).  
- **Robustness**: Null-target check added improves method reliability.  
- **Maintainability**: Tests use only Mockito stubs, no external dependencies—ideal for CI.

---

### 8. Conclusion  
After one iteration, the test suite meets full coverage by equivalence-class partitioning and boundary-value analysis. It thoroughly validates `VoteServiceImpl` behavior and is ready for integration into CI/CD pipelines.


