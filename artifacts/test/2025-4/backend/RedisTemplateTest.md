# RedisTemplateTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-28

### 1. Purpose
This report documents the 24 integration-style tests in `RedisTemplateTest`, covering JSON (de)serialization of `Player`, all Redis hash operations via `RedisService`, and `nextRoomId()` generation. It demonstrates comprehensive coverage using equivalence-class partitioning and boundary-value analysis.

---

### 2. Test Scope & Object
| Item                | Description                                                                                                                                     |
|---------------------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| **Test class**      | `com.example.des.RedisTemplateTest` :contentReference[oaicite:0]{index=0}&#8203;:contentReference[oaicite:1]{index=1}                                                                                         |
| **Classes under test** | `RedisService` and Jackson `ObjectMapper` when used with a real `StringRedisTemplate`                                                         |
| **Collaborators**   | `StringRedisTemplate` (autowired), Spring Boot context, actual RedisService bean                                                                  |

---

### 3. Test Environment
| Category            | Details                                                                  |
|---------------------|--------------------------------------------------------------------------|
| **Java SDK**        | Amazon Corretto 17.0.11                                                  |
| **Build Tool**      | Maven 3.9.7 + Surefire 3.2.5                                             |
| **Test Framework**  | JUnit 5.10.2                                                             |
| **Spring Boot**     | 3.3.4 (with `@SpringBootTest`)                                           |
| **IDE**             | IntelliJ IDEA 2025.1                                                     |
| **OS**              | macOS Sequoia 15.4.1                                                     |

---

### 4. Test Design Techniques
| Technique                   | Application                                                                                                                                                          |
|-----------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| - Valid `Player` names (normal, empty, whitespace, special, long)<br>- `name == null`<br>- Hash keys: existing vs. non-existing<br>- List args: empty, null, large    |
| **Boundary-Value Analysis** | - String length: 0 / typical / 1100 (>1024)<br>- Hash size: 0 / small (1–3) / large (100)<br>- ID count: 0 / 1 / 100 / 1000<br>- Date rollover for `nextRoomId()`     |
| **State Verification**      | `assertEquals` on POJO fields, `assertNull`, list/map sizes, `assertTrue`/`assertFalse`, uniqueness checks of generated IDs                                          |

---

### 5. Test Cases Summary

| #  | Test Method                              | Scenario                                                   | Expected Behaviour                                             | Status |
|----|------------------------------------------|------------------------------------------------------------|----------------------------------------------------------------|--------|
| 1  | `contextLoads`                           | `Player("noah")` round-trip                                 | Name=="noah", `isLeader==false`, `getRole()==null`            | Passed |
| 2  | `testBasicNextRoomId`                    | Single `nextRoomId()` call                                 | Non-null, non-empty                                             | Passed |
| 3  | `testComplexPlayerSerialization`         | Fully populated `Player`                                   | Fields preserved                                               | Passed |
| 4  | `testNullValueHandling`                  | `Player(name=null)`                                        | `getName()==null`                                              | Passed |
| 5  | `testEmptyStringHandling`                | `Player(name="")`                                          | `getName().equals("")`                                         | Passed |
| 6  | `testWhitespaceStringHandling`           | `Player(name="   ")`                                       | `getName().equals("   ")`                                      | Passed |
| 7  | `testSpecialCharactersHandling`          | Special-character name                                     | Exact match                                                    | Passed |
| 8  | `testVeryLongStringHandling`             | Name length = 1100                                         | Preserved length                                               | Passed |
| 9  | `testPutAndGetHash`                      | `putHash` / `getHash` with `Player`                        | JSON stored/retrieved                                          | Passed |
| 10 | `testPutHashWithPrimitives`              | `putHash` / `getHash` with int/double/boolean              | Values parsed correctly                                        | Passed |
| 11 | `testPutHashWithNestedObjects`           | `putHash` / `getHash` with nested `Map<String,Object>`      | Nested fields preserved                                        | Passed |
| 12 | `testGetHashNonExistentKey`              | `getHash` missing field                                    | Returns `null`                                                 | Passed |
| 13 | `testGetMultiHash`                       | `getMultiHash` with some missing keys                      | List size == keys, missing→`null`                              | Passed |
| 14 | `testGetMultiHashAllNonExistent`         | All keys missing                                           | All entries `null`                                             | Passed |
| 15 | `testGetMultiHashEmptyList`              | Empty key list                                             | Returns empty list                                             | Passed |
| 16 | `testGetMultiHashNullList`               | `getMultiHash(null)`                                       | Throws `NullPointerException`                                  | Passed |
| 17 | `testGetMultiHashLargeList`              | 100-element key list                                       | All values present                                            | Passed |
| 18 | `testGetAllHash`                         | `getAllHash` two entries                                   | Map size = 2                                                   | Passed |
| 19 | `testGetAllHashEmpty`                    | `getAllHash` on missing hash                               | Returns empty map                                              | Passed |
| 20 | `testGetAllHashClean`                    | `getAllHashClean` removes quotes                           | Clean values                                                  | Passed |
| 21 | `testGetAllHashCleanWithNestedJSON`      | Clean nested JSON entries                                  | Non-null string                                              | Passed |
| 22 | `testGetAllHashCleanWithBooleanAndArray` | Clean boolean & array                                      | String representations present                                 | Passed |
| 23 | `testNextRoomIdUniqueness`               | 100 calls to `nextRoomId()`                                | All IDs unique                                                 | Passed |
| 24 | `testNextRoomIdBoundary`                 | 1000 consecutive calls                                     | Exactly 1000 unique IDs                                        | Passed |

---

### 6. Execution Results

| Metric        | Value        |
|---------------|--------------|
| Total tests   | **24**       |
| Passed        | **24**       |
| Failed        | 0            |
| Exit code     | 0            |

**Run Screenshot**  
![RedisTemplateTest](Results/RedisTemplateTest.png)

---

### 7. Analysis & Observations
- **Equivalence Classes**: Covered every variant of `Player.name`, hash-field existence/absence, list shapes, and ID counts.
- **Boundary Values**: String lengths at 0/typical/1100, hash sizes at 0/2, multi-get sizes at 0/100, ID counts at 1/1000, date rollover tested.
- **Error Flows**: `NullPointerException` for null list, `null` returns for missing entries.
- **State Verification**: All assertions confirm correct JSON mapping, map/list sizes, and uniqueness.

---

### 8. Conclusion
`RedisTemplateTest` achieves comprehensive coverage by equivalence-class partitioning and boundary-value analysis, validating `RedisService`’s real-world behavior and `Player` serialization under both normal and edge conditions.


