# Dice Module – Unit Test Report  

**Author:** Wenyao Wang  **Date:** 2025-04-27

### 1. Purpose  
This document summarises the unit tests written for the **Dice** utility class and details the test design techniques, tools, environment, execution results, and key observations.

---

### 2. Test Scope & Object  
| Item | Description |
|------|-------------|
| **Class under test** | `Dice` |
| **Method tested** | `List<Integer> returnRandomNumbers(int numOfDice)` |
| **Responsibility** | Generate *N* pseudo-random integers in **[1 … 6]** |

---

### 3. Test Environment  
| Category | Details |
|----------|---------|
| **Language / SDK** | Java 17 (Amazon Corretto 17.0.11) |
| **Build Tool** | Maven 3.9.7 – Surefire plugin 3.2.5 |
| **Unit-Test Framework** | **JUnit 5** (Jupiter API 5.10.2) |
| **IDE & Runner** | IntelliJ IDEA 2025.1 (JUnit runner) |
| **OS** | **macOS Sequoia 15.4.1** |

---

### 4. Test Design Techniques  
| Technique | Application |
|-----------|-------------|
| **Equivalence Partitioning** | Input divided into three classes:<br>1. *Valid* `numOfDice > 0`<br>2. *Boundary* `numOfDice = 0`<br>3. *Invalid* `numOfDice < 0` |
| **Boundary-Value Analysis** | Checked that the method returns an empty list for the lower boundary (0) and handles negative values safely. |
| **State Verification** | Assertions confirm list size, value range, and emptiness where appropriate. |

---

### 5. Test Cases Summary  

| # | Test Method | Input (`numOfDice`) | Expected Behaviour | Status |
|---|-------------|--------------------|--------------------|--------|
| TC-1 | `testReturnRandomNumbers` | 5 | List length = 5; each value ∈ [1, 6] | ✔ Passed |
| TC-2 | `testReturnRandomNumbersWithZeroDice` | 0 | Empty list | ✔ Passed |
| TC-3 | `testReturnRandomNumbersWithNegativeDice` | −3 | Empty list | ✔ Passed |


---

### 6. Execution Results  
*Command:* `mvn test` (triggered via IntelliJ runner)

| Metric | Value |
|--------|-------|
| Total tests | **3** |
| Passed | **3** |
| Failed | 0 |
| Skipped | 0 |
| Total time | 18 ms |
| JVM exit code | 0 |

**Run Screenshot**  
![DiceTest](Results/DiceTest.png)
---

### 7. Analysis & Observations  

1. **Functional correctness** – The method behaves correctly across all tested partitions.  
2. **Robustness** – Invalid and boundary inputs are handled gracefully without exceptions.  
3. **Maintainability** – Tests are isolated, deterministic, and run in <20 ms, making them suitable for CI pipelines.

---

### 8. Conclusions  

The current unit tests give high confidence that `returnRandomNumbers` meets its specification for normal, boundary, and invalid inputs. The Dice module is **test-complete** for functional requirements at the unit level.


