## RoleHolder – Unit Test Report  

**Author:** Wenyao Wang  **Date:** 2025-04-28

### 1. Purpose  
This report documents the 13 unit tests for the `RoleHolder` class, covering all CRUD operations and boundary conditions to ensure complete functional correctness.

---

### 2. Test Scope & Object  
| Item                  | Description                                        |
|-----------------------|----------------------------------------------------|
| **Class under test**  | `com.example.des.util.RoleHolder`                  |
| **Public methods**    | `RoleHolder()`, `addRole`, `getRole`, `removeRole`, `hasRole` |
| **Collaborators**     | None (uses only `Role` and internal `roleMap`)     |

---

### 3. Test Environment  
| Category            | Details                          |
|---------------------|----------------------------------|
| **Java SDK**        | Amazon Corretto 17.0.11          |
| **Build Tool**      | Maven 3.9.7 + Surefire 3.2.5     |
| **Test Framework**  | JUnit 5.10.2                     |
| **IDE**             | IntelliJ IDEA 2025.1             |
| **OS**              | macOS Sequoia 15.4.1             |

---

### 4. Test Design Techniques  
| Technique                   | Application                                                                                                                                           |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Inputs divided into:<br>1. *Null* arguments<br>2. *Existing* keys<br>3. *Non-existing* keys                                                          |
| **Boundary-Value Analysis** | Map size boundaries:<br>- *Initial size = 7*<br>- *After clear = 0*<br>- *After add = 1*                                                              |
| **State Verification**      | Assertions on `roleMap.size()`, return values of `getRole`, `removeRole`, `hasRole`, and correct exceptions for null inputs                           |

---

### 5. Test Cases Summary  

| #  | Test Method                           | Scenario                                           | Expected Behaviour                                                       | Status |
|----|---------------------------------------|----------------------------------------------------|---------------------------------------------------------------------------|--------|
| 1  | `testInitialiseRoleHolderWithDefaultRole` | Default constructor initializes 7 predefined roles | `roleMap.size() == 7` and each default role name returns non-null `Role` | Passed |
| 2  | `testAddNullRole`                     | `addRole(null)`                                    | Throws `NullPointerException`                                             | Passed |
| 3  | `testAddNewRole`                      | Add a new role with unique name                    | `roleMap.get(name)` returns the added `Role`                              | Passed |
| 4  | `testAddRoleWithExistingRoleName`     | Add a role whose name matches an existing key      | Existing entry is overwritten by the new `Role`                           | Passed |
| 5  | `testGetRoleWithNullName`             | `getRole(null)`                                    | Throws `NullPointerException`                                             | Passed |
| 6  | `testRetrieveRole`                    | Retrieve a previously added role                   | Returns the correct `Role`                                                | Passed |
| 7  | `testRetrieveANonExistentRole`        | Retrieve a role that was never added               | Returns `null`                                                            | Passed |
| 8  | `testRemoveRoleWithNullName`          | `removeRole(null)`                                 | Throws `NullPointerException`                                             | Passed |
| 9  | `testRemoveRole`                      | Remove an existing role                            | Returns removed `Role`; subsequent `getRole(name)` returns `null`         | Passed |
| 10 | `testRemoveNonExistingRole`           | Remove a non-existent role                         | Returns `null`                                                            | Passed |
| 11 | `testHasRoleWithNullName`             | `hasRole(null)`                                    | Throws `NullPointerException`                                             | Passed |
| 12 | `testCheckExistenceOfRole`            | Check existence for existing and non-existent names| `hasRole(existing) == true`, `hasRole(nonExisting) == false`             | Passed |
| 13 | `testOperationsOnEmptyRoleHolder`     | Clear all default roles then operate on empty map  | After clear: size = 0; `getRole`/`removeRole` return `null`; `hasRole` returns `false`; can add new role | Passed |

---

### 6. Execution Results  

| Metric        | Value    |
|---------------|----------|
| Total tests   | **13**   |
| Passed        | **13**   |
| Failed        | 0        |
| Skipped       | 0        |
| Total time    | 34 ms    |
| JVM exit code | 0        |

**Run Screenshot**  
![RoleHolderTest](Results/RoleHolderTest.png)

---

### 7. Analysis & Observations  
- **Equivalence Classes**: Covered null inputs, existing vs. non-existing keys, overwrite behavior.  
- **Boundary Values**: Verified map size at initial (7), empty (0), and single-entry (1).  
- **State Verification**: Checked correct `Role` instances returned, exceptions thrown, and map mutations (`addRole`, `removeRole`).  
- **Robustness**: Null checks prevent invalid operations; map remains thread-safe via `ConcurrentHashMap`.  

---

### 8. Conclusion  
The `RoleHolderTest` suite fully exercises all methods of `RoleHolder` according to equivalence-class partitioning and boundary-value analysis. It achieves comprehensive coverage and confirms the correct handling of both normal and exceptional scenarios.


