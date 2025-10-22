

# ChatServiceImplTest – Unit Test Report

**Author:** Wenyao Wang  **Date:** 2025-04-29

### 1. Purpose  
This report documents the **8** unit tests in **`ChatServiceImplTest`**, which verify the behavior of `ChatServiceImpl`’s `getChatHistory` and `storeChatHistory` methods under normal, boundary, and error conditions.

---

### 2. Test Scope & Object  
| Item                    | Description                                                                             |
|-------------------------|-----------------------------------------------------------------------------------------|
| **Class under test**    | `com.example.des.services.impl.ChatServiceImpl`                                         |
| **Methods exercised**   | `getChatHistory(String roomId, String channelId)`, `storeChatHistory(String roomId, String channelId, ChatMessageDto message)` |
| **Collaborators mocked**| `RedisService`                                                                          |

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
| Technique                   | Application                                                                                                                                                      |
|-----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Equivalence Partitioning**| Input partitions:<br>- Normal IDs (non-empty)<br>- Empty IDs (`""`)<br>- Special‐character IDs<br>- Redis success vs. Redis exception                              |
| **Boundary-Value Analysis** | Tested empty (`""`) and typical non‐empty IDs;<br>large dataset (1000 entries) for `getChatHistory`                                                              |
| **State Verification**      | Verified calls to `redisService.getAllHash` and `redisService.putHash` with correct keys;<br>validated returned list size and contents;<br>checked UUID format |

---

### 5. Test Cases Summary  

| #   | Test Method                                    | Scenario                                                     | Expected Behaviour                                                                                             | Status |
|-----|------------------------------------------------|--------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------|--------|
| 1   | `testGetChatHistoryWithRedisException`         | Redis throws RuntimeException in `getAllHash`                | `getChatHistory` propagates the same exception                                                               | Passed |
| 2   | `testGetChatHistoryWithEmptyStringParameters`  | `roomId = ""`, `channelId = ""`                              | Calls `getAllHash` with key `room::channel:`; returns list of values                                           | Passed |
| 3   | `testGetChatHistoryWithSpecialCharacters`      | IDs contain special characters                               | Calls `getAllHash` with correctly encoded key; returns history                                                 | Passed |
| 4   | `testGetChatHistoryWithLargeDataSet`           | Redis returns 1000 entries                                    | `getChatHistory` returns list of size 1000                                                                    | Passed |
| 5   | `testGetChatHistorySingleMessage`              | Redis returns exactly one entry                              | Returned list size = 1; content matches single message                                                         | Passed |
| 6   | `testStoreChatHistoryWithRedisException`       | Redis throws RuntimeException in `putHash`                   | `storeChatHistory` propagates the same exception                                                               | Passed |
| 7   | `testStoreChatHistoryWithEmptyStringParameters`| `roomId = ""`, `channelId = ""` on `storeChatHistory`         | Invokes `putHash` with key `room::channel:`, any UUID, and the message                                          | Passed |
| 8   | `testStoreChatHistorySingleMessage`            | Normal `storeChatHistory` call                               | Captures key `room:room1:channel:channel1`, valid UUID format, and same `ChatMessageDto`                       | Passed |

---

### 6. Execution Results  

| Metric        | Value           |
|---------------|-----------------|
| Total tests   | **8**           |
| Passed        | **8**           |
| Failed        | 0               |
| Total time    | 794 ms         |
| JVM exit code | 0               |

**Run Screenshot**  
![ChatServiceImplTest Pass](Results/ChatServiceImplTest.png)

---

### 7. Analysis & Observations  
- **Equivalence Classes**: Covered non‐empty, empty, and special‐character IDs; verified both happy‐path and Redis‐error path.  
- **Boundary Values**: Empty strings (`""`), large collection (1000 entries).  
- **State Verification**: Confirmed correct construction of Redis key, invocation count, and handling of returned map values.  
- **UUID Validation**: Ensured `storeChatHistory` generates a valid UUID for each entry.

---

### 8. Conclusion  
The `ChatServiceImplTest` suite thoroughly exercises `getChatHistory` and `storeChatHistory` across normal, boundary, and error scenarios. It aligns with equivalence‐class and boundary‐value testing techniques, providing comprehensive coverage for the chat‐history functionality.  
