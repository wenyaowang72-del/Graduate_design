# RedisServiceMockTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose
This report documents the 5 mock-based unit tests in `RedisServiceMockTest`, focusing on `RedisService`’s error handling (connection failures, JSON exceptions) and counter-increment logic, without any real Redis dependency.

---

### 2. Test Scope & Object
| Item                  | Description                                                                                     |
|-----------------------|-------------------------------------------------------------------------------------------------|
| **Test class**        | `com.example.des.RedisServiceMockTest` :contentReference[oaicite:2]{index=2}&#8203;:contentReference[oaicite:3]{index=3}                                        |
| **Class under test**  | `com.example.des.util.RedisService`                                                             |
| **Mock collaborators**| `StringRedisTemplate`, its `ValueOperations<String,String>`, `HashOperations<String,Object,Object>` |

---

### 3. Test Environment
| Category            | Details                                 |
|---------------------|-----------------------------------------|
| **Java SDK**        | Amazon Corretto 17.0.11                 |
| **Build Tool**      | Maven 3.9.7 + Surefire 3.2.5            |
| **Test Framework**  | JUnit 5.10.2                            |
| **Mocking Library** | Mockito 5.10                            |
| **Spring Boot**     | 3.3.4 (`@SpringBootTest` for context)   |
| **IDE**             | IntelliJ IDEA 2025.1                    |
| **OS**              | macOS Sequoia 15.4.1                    |

---

### 4. Test Design Techniques
| Technique                   | Application                                                                           |
|-----------------------------|---------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| - *Connection failure* scenario<br>- *Missing hash field*<br>- *JSON processing errors* |
| **Boundary-Value Analysis** | - Counter values: 1 then 2 (simulated increment responses)                            |
| **State Verification**      | - `assertThrows` for exceptions<br>- `verify(...)` for correct `increment` invocations |

---

### 5. Test Cases Summary

| #  | Test Method                     | Scenario                                       | Expected Behaviour                                     | Status |
|----|---------------------------------|------------------------------------------------|--------------------------------------------------------|--------|
| 1  | `testRedisConnectionFailure`    | `opsForValue().increment()` throws connection exception | Propagates `RedisConnectionFailureException`            | Passed |
| 2  | `testGetNonExistentHash`        | `opsForHash().get()` returns `null`            | `redisService.getHash(...) == null`                    | Passed |
| 3  | `testJsonProcessingException`   | Jackson `writeValueAsString` throws exception  | Propagates `JsonProcessingException`                    | Passed |
| 4  | `testJsonParseException`        | `getHash` returns malformed JSON               | `ObjectMapper.readValue(...)` throws `JsonParseException` | Passed |
| 5  | `testNextRoomIdAcrossDayBoundary` | Simulate two different `increment()` results   | `increment(...)` called twice; two different IDs generated | Passed |

---

### 6. Execution Results

| Metric        | Value   |
|---------------|---------|
| Total tests   | **5**   |
| Passed        | **5**   |
| Failed        | 0       |
| Total time    | 360 ms   |
| Exit code     | 0       |

**Run Screenshot**  
![RedisServiceMockTest](Results/RedisServiceMockTest.png)

---

### 7. Analysis & Observations
- **Equivalence Classes**: Connection errors, missing data, JSON serialization/parsing failures, incremental counter progression.
- **Boundary Values**: Counter returns 1 then 2 to simulate day-boundary change.
- **Error Flows**: All exception paths in `RedisService` are invoked and verified.
- **State Verification**: `verify(valueOps, times(2))` confirms correct interaction with Redis template.

---

### 8. Conclusion
`RedisServiceMockTest` fully validates `RedisService`’s internal error handling and counter logic by mocking its dependencies, achieving comprehensive equivalence-class and boundary-value coverage without relying on a real Redis instance.


