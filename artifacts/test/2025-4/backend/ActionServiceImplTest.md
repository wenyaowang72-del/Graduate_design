# ActionServiceImplTest – Unit Test Report


**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose  
This report documents the **31** unit tests in **`ActionServiceImplTest`**, which verify the behavior of `ActionServiceImpl`’s methods under various scenarios including normal operation, boundary conditions, error handling, and null-input safety. 

---

### 2. Test Scope & Object  
| Item                    | Description                                                                                             |
|-------------------------|---------------------------------------------------------------------------------------------------------|
| **Class under test**    | `com.example.des.services.impl.ActionServiceImpl`                                                       |
| **Methods exercised**   | `storeAction`, `getActionJson`, `getActionJsonsByRound`, `addAction`, `addArgumentForRoom`,<br>`removeArgumentForRoom`, `getCurrentAction`, `getCurrentArguments`,<br>`updateArgumentForRoom`, `rollDice`, `calculateScore`, `getActionsForCurrentRound` |
| **Collaborators mocked**| `RedisService`, `RoleHolder`, `GameService`, `ObjectMapper`, `TimerBuilder`                             |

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
| Technique                   | Application                                                                                                                                                 |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| – `storeAction`: round ∈ {positive, zero, negative}<br>– `getActionJson`: redis returns non-null / null / empty string<br>– `addAction`: game exists vs. null, valid vs. invalid state |
| **Boundary-Value Analysis** | – `round` at 0 and –1<br>– dice values at [1,1] and [6,6]<br>– `actionDto.description` at `null` and `""`                                                   |
| **Exception Testing**       | – JSON serialization failure in `storeAction`<br>– JSON deserialization failure in `getActionsForCurrentRound`<br>– null-parameter calls throw or return null |
| **State Verification**      | – `addAction`: first vs. non-first action triggers `confirmAction` and `setArgumentTimer` appropriately<br>– lock/unlock usage in invalid-state errors      |

---

### 5. Test Cases Summary  

| #  | Test Method                                       | Scenario                                                                                      | Expected Behaviour                                                                                                                                    | Status |
|----|---------------------------------------------------|-----------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| 1  | `testStoreAction`                                 | Valid call to `storeAction`                                                                   | Invoke `redisService.putHash("room123:round1:", "Russia", action)`                                                                                   | Passed |
| 2  | `testStoreActionWithBoundaryRoundValues`          | `round = 0` and `round = -1`                                                                  | Still call `redisService.putHash` for both boundary values                                                                                             | Passed |
| 3  | `testStoreAction_JsonException`                   | `redisService.putHash` throws `JsonProcessingException`                                       | Exception is propagated                                                                                                                                 | Passed |
| 4  | `testStoreAction_NullParameters`                  | `action = null`                                                                               | Still call `redisService.putHash` with `null`                                                                                                          | Passed |
| 5  | `testGetAction`                                   | Valid `getActionJson` return                                                                  | Return `"someJsonString"`                                                                                                                               | Passed |
| 6  | `testGetActionJson_NotExist`                      | Redis returns `null`                                                                          | Return `null`                                                                                                                                             | Passed |
| 7  | `testGetActionJson_NullParameters`                | `roomId = null` or `role = null`                                                              | Return `null`                                                                                                                                             | Passed |
| 8  | `testGetActionByRound`                            | `roleHolder.getRoleMap()` empty                                                              | Return list from `redisService.getMultiHash`                                                                                                             | Passed |
| 9  | `testGetActionJsonsByRoundWithEmptyRoleMap`       | `roleMap` empty                                                                               | Return empty list                                                                                                                                         | Passed |
| 10 | `testGetActionJsonsByRound_NonEmptyRoleMap`       | Multiple roles in `roleHolder.getRoleMap()`                                                  | Return actions for all roles                                                                                                                              | Passed |
| 11 | `testUpdateAction_SuccessfullyUpdate`             | First `addAction` when `currentAction` is empty                                              | Call `updateCurrentAction`, `confirmAction`, `setArgumentTimer`                                                                                           | Passed |
| 12 | `testUpdateAction_GameNotFound`                   | `gameService.getGameContext` returns `null`                                                  | Throw `Exception("Game not found for room: 123")`                                                                                                         | Passed |
| 13 | `testAddAction_InvalidGameState`                  | `turnStatus != ACTION_FORMATION`                                                             | Throw exception `"Cannot add action: game is not in ACTION_FORMATION phase"` and lock/unlock                                                             | Passed |
| 14 | `testUpdateActionEmptyDescription`                | `actionDto.description = ""`                                                                 | Call `updateCurrentAction("")`                                                                                                                            | Passed |
| 15 | `testAddAction_NotFirstAction`                    | Non-first action (existing description)                                                      | Return `false`; do **not** call `confirmAction` or `setArgumentTimer`                                                                                     | Passed |
| 16 | `testAddAction_NullParameters`                    | `actionDto = null` or `roomId = null`                                                        | Throw exception                                                                                                                                           | Passed |
| 17 | `testAddArgumentForRoom`                          | Valid `addArgumentForRoom`                                                                   | Set argument `round` and `role`, then call `game.addArgument`                                                                                             | Passed |
| 18 | `testRemoveArgumentForRoom`                       | Valid `removeArgumentForRoom`                                                                | Call `game.removeArgument`                                                                                                                                 | Passed |
| 19 | `testGetCurrentActionWhenGameIsNull`              | `gameService.getGameContext` returns `null`                                                  | Return `null`                                                                                                                                              | Passed |
| 20 | `testGetCurrentArgumentsWhenGameIsNull`           | `gameService.getGameContext` returns `null`                                                  | Return `null`                                                                                                                                              | Passed |
| 21 | `testGetCurrentArgumentsMultipleElements`         | `currentAction.arguments` contains multiple elements                                         | Return set with 2 elements                                                                                                                                 | Passed |
| 22 | `testUpdateArgumentForRoom`                       | Matching `description` in arguments                                                          | Mark argument `valid = true`                                                                                                                               | Passed |
| 23 | `testUpdateArgumentForRoom_NoMatchingDescription` | No argument matches `description`                                                            | Do **not** change any argument                                                                                                                             | Passed |
| 24 | `testRollDice`                                    | Valid `rollDice` call                                                                        | Return list of size 2 with values ∈ [1,6] and call `action.setDiceList`                                                                                  | Passed |
| 25 | `testCalculateScore_Success`                      | Valid `calculateScore` with support and oppose arguments                                      | Compute `pros=1, cons=1, diceSum=7, totalScore=7`                                                                                                        | Passed |
| 26 | `testCalculateScore_EmptyArguments`               | `currentAction.arguments` empty                                                              | Throw `Exception("Oops! the action is empty")`                                                                                                           | Passed |
| 27 | `testCalculateScore_EmptyDice`                    | `rollDice` returns empty list                                                                | Throw `Exception("Oops! the dice is empty")`                                                                                                              | Passed |
| 28 | `testCalculateScore_MinimumDiceValues`            | Dice values = [1,1]                                                                           | Compute `pros=1, cons=0, diceSum=2, totalScore=3`                                                                                                        | Passed |
| 29 | `testCalculateScore_MaximumDiceValues`            | Dice values = [6,6]                                                                           | Compute `pros=0, cons=1, diceSum=12, totalScore=11`                                                                                                      | Passed |
| 30 | `testGetActionsForCurrentRound`                   | Valid `getActionsForCurrentRound` with 3 roles                                                | Return 3 actions; last one is `currentAction`                                                                                                            | Passed |
| 31 | `testGetActionsForCurrentRound_DeserializationException` | Malformed JSON from `getActionJson`                                                          | Throw `JsonProcessingException`                                                                                                                          | Passed |

---

### 6. Execution Results  

| Metric        | Value               |
|---------------|---------------------|
| Total tests   | **31**              |
| Passed        | **31**              |
| Failed        | 0                   |
| Total time    | 1.503 s             |
| JVM exit code | 0                   |

**Run Screenshot**  
![ActionServiceImplTest](./Results/ActionServiceImplTest.png)

---

### 7. Analysis & Observations
- **Null-Input coverage** : Add tests for each method to receive 'null' parameters to ensure that 'addAction', 'storeAction', and 'getActionJson' behave safely in case of exceptions or empty input.
- **Role Mapping Branch** : In addition to the empty mapping, multiple role scenarios were tested to verify that 'getActionJsonsByRound' can correctly handle any number of roles.
- **Boundary Value Testing** : Specialized verification was conducted on 'round' (0, -1) and 'dice' ([1,1], [6,6]) to enhance the robustness of the business under boundary conditions.
- **Abnormal scenario perfect** : outside the serialization failure, also added deserialization test failure, ensure ` getActionsForCurrentRound ` exception correctly.
- **Status and lock Verification** : The lock operation (' Lock '/' unlock ') and error message of 'addAction' in the invalid state are verified to ensure thread safety and correct error handling.

---

### 8. Conclusion
Through equivalence class partitioning, boundary value analysis and comprehensive exception testing, 'ActionServiceImplTest' now provides a high degree of coverage for the core logic, boundary conditions and error branches of 'ActionServiceImpl', effectively ensuring the correctness of behavior in common and extreme scenarios.
