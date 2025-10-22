# GameServiceTest – Unit Test Report  

**Author:** Wenyao Wang  **Date:** 2025-04-28

### 1. Purpose  
This report documents the 10 unit tests in **`GameServiceTest`**, covering game lifecycle management, turn progression, voting state checks, synchronization data assembly, and concurrent access for `GameServiceImpl`.

---

### 2. Test Scope & Object  
| Item                  | Description                                                                                   |
|-----------------------|-----------------------------------------------------------------------------------------------|
| **Class under test**  | `com.example.des.services.impl.GameServiceImpl`                                              |
| **Public methods**    | `addGame`/`getGameContext`/`removeGame`, `isValidGame`, `finishTurn`, `getCurrentTurnStatus`,<br>`checkOperationIsValid`, `isVoting`, `voteFinished`, `getSynData`, `validNegotiation` |
| **Collaborators mocked** | `ActionService`, `ChatService`, `TimerBuilder`                                           |

---

### 3. Test Environment  
| Category            | Details                              |
|---------------------|--------------------------------------|
| **Java SDK**        | Amazon Corretto 17.0.11              |
| **Build Tool**      | Maven 3.9.7 + Surefire 3.2.5         |
| **Test Framework**  | JUnit 5.10.2                         |
| **Mocking Library** | Mockito 5.10                          |
| **IDE**             | IntelliJ IDEA 2025.1                 |
| **OS**              | macOS Sequoia 15.4.1                 |

---

### 4. Test Design Techniques  
| Technique                   | Application                                                                                                                                           |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| - *Valid* vs. *non-existent* room IDs<br>- *Valid* vs. *invalid* user names in `getSynData`<br>- *Correct* vs. *incorrect* phase codes             |
| **Boundary-Value Analysis** | - Turn status transitions: `FREE_ARGUMENTS` vs. other values<br>- Voting phase boundaries: `currentRound = rounds+1` vs. `+2`                          |
| **State Verification**      | - Verify side-effects on `Game` (turnStatus, currentRound) via assertions<br>- `verify(...)` calls on `ActionService.storeAction` and `TimerBuilder`  |

---

### 5. Test Cases Summary  

| #  | Test Method                       | Scenario                                                            | Expected Behaviour                                                                                  | Status |
|----|-----------------------------------|---------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|--------|
| 1  | `testIsValidGame`                 | Game added vs. not added                                           | `true` for existing room; `false` otherwise                                                         | Passed |
| 2  | `testFinishTurn`                  | Valid room in `FREE_ARGUMENTS` status                               | Returns `true`; `turnStatus` advances to `ACTION_FORMATION`; mocks `storeAction` & `setActionTimer` | Passed |
| 3  | `testFinishTurnGameNotFound`      | `finishTurn` with non-existent room                                 | Throws `Exception("Game not found for room: ...")`                                                 | Passed |
| 4  | `testGetCurrentTurnStatus`        | Current status for existing vs. non-existent room                   | Returns actual `turnStatus`; `-1` for missing room                                                  | Passed |
| 5  | `testCheckOperationIsValid`       | Expected status matches vs. does not match                          | Returns `true` when equal; `false` otherwise                                                        | Passed |
| 6  | `testIsVoting`                    | `currentRound` below, at, and beyond voting threshold                | `false` initially; `true` when `currentRound == rounds+1`; missing room throws `GameNotFoundException` | Passed |
| 7  | `testVoteFinished`                | `currentRound` below and beyond voting-finished threshold            | `false` initially; `true` when `currentRound >= rounds+2`; missing room throws `GameNotFoundException` | Passed |
| 8  | `testGetSynData`                  | Valid vs. unknown user vs. unknown room                              | Returns populated `SynDataDto`; unknown user → `UserNotFoundException`; missing room → `GameNotFoundException` | Passed |
| 9  | `testValidNegotiation`            | `currentNegotiatingTarget` matching vs. not matching vs. `null`     | Returns `true` if DTO target equals game’s target; `false` otherwise                                 | Passed |
| 10 | `testConcurrentAddGame`           | Multiple threads calling `addGame` concurrently                      | Final game context is non-null; settings reflect one of the added games                             | Passed |

---

### 6. Execution Results  

| Metric        | Value        |
|---------------|--------------|
| Total tests   | **10**       |
| Passed        | **10**       |
| Failed        | 0            |
| Total time    | 717 ms       |
| JVM exit code | 0            |

**Run Screenshot**  
![GameServiceTest](Results/GameServiceTest.png)

---

### 7. Analysis & Observations  
- **Coverage**  
  - All valid and invalid room IDs, user-not-found and game-not-found branches are tested.  
  - Turn progression and phase checks span the key boundary values (`FREE_ARGUMENTS` → `ACTION_FORMATION`; voting thresholds).  
- **Concurrency**  
  - `addGame` under concurrent threads is validated for thread-safe behavior via `ConcurrentHashMap`.  

---

### 8. Conclusion  
The `GameServiceTest` suite thoroughly exercises all **actively used** paths in `GameServiceImpl` according to equivalence-class partitioning and boundary-value analysis.  

