# Artifacts for DEG

This page provides quick access and summaries for all major project artifacts, following the exact order and structure of our artifacts folder in the repository.

---

## 📋 Table of Contents

- [📚 Coding Standards](#-coding-standards)
- [📊 Design Concept](#-design-concept)
- [🎨 Prototypes](#-prototypes)
- [🏗️ Technologies and Architecture](#-technologies-and-architecture)
- [📡 APIs Documentation](#-apis-documentation)

---

## 📚 Coding Standards

Our project follows these established coding standards to ensure consistency and maintainability.

### 1. 🔹 Frontend Coding Standard

#### 1.1. Introduction
This documentation defines the coding standard for the frontend with React framework, which includes the folder structure of the source files, coding styles of javascript.

#### 1.2. Source File Structure
- **assets:** For storing images, fonts, or any static assets
- **components:** Reusable components like buttons, forms, modals, etc
- **hooks:** Custom React hooks for shared logic
- **pages:** Each route or page has its own container here
- **services:** API services for interacting with backend endpoints
- **utils:** Utilities for universal logic that is not related to business logic
- **styles:** Global or reusable style definitions

#### 1.3. Naming Conventions

**Files and Folders**
- Use **PascalCase** for component files and folders
  - Examples: `MyComponent.js`, `HomePage.js`

**Variables, Functions, and Props**
- Use **camelCase** for variables and function names
- Use **PascalCase** for component names

Example:
```
const fetchData = async () => { /* ... */ };
const MyComponent = () => { /* ... */ };
```

**Constants**
- Use **UPPERCASE_SNAKE_CASE** for constants

Example:
```
const API_URL = 'https://api.example.com';
```

#### 1.4. Code Formatting

**Comment Style**

- Single line comments
```
// Change heading:
document.getElementById("myH").innerHTML = "My First Page";

// Change paragraph:
document.getElementById("myP").innerHTML = "My first paragraph.";
```

- Multi-line comments
```
/*
The code below will change
the heading with id = "myH"
and the paragraph with id = "myP"
in my web page:
*/
document.getElementById("myH").innerHTML = "My First Page";
document.getElementById("myP").innerHTML = "My first paragraph.";
```

### 2. 🔹 Backend Coding Standard

#### 2.1. Introduction
This documentation defines the coding standard for the backend with Spring framework, including folder structure of the source files, coding styles of Java.

#### 2.2. Code Formatting

**File Encoding: UTF-8**
Source files must be encoded using `UTF-8`.

**Indentation**
Indentation uses tabs (4 spaces).

**Braces**
Always use curly braces `{}` for all control structures (`if`, `for`, `while`, etc.), even for single statements.

- Opening brace `{` should be at the end of the line where the block starts
- Closing brace `}` should be on its own line

**Example:**
```
if (condition) {
    // Do something
} else {
    // Do something else
}
```

**Line Length**
**Maximum line length:** 100 characters. Break long lines at logical points, like after operators or commas.

**Example:**
```
public class LongLineExample {
    public void longLineMethod() {
        someMethod(argumentOne, argumentTwo, argumentThree,
                argumentFour);
    }
}
```

#### 2.3. Naming Conventions

**Class and Interface Naming**
- Use **PascalCase** for class and interface names
- Class names should be **nouns** and interfaces should describe capabilities

**Example:**
```
public class UserService {
    // Class implementation
}

public interface UserRepository {
    // Interface implementation
}
```

**Method Naming**
- Use **camelCase** for method names
- Method names should be verbs or verb phrases describing the action performed

**Example:**
```
public class UserService {
    public List<User> getAllUsers() {
        // Method implementation
    }
}
```

**Variable Naming**
- Use **camelCase** for variable and parameter names
- Use descriptive names that convey meaning

**Example:**
```
public class UserService {
    private List<User> userList;
    
    public void addUser(User newUser) {
        userList.add(newUser);
    }
}
```

**Constant Naming**
- Use **UPPER_CASE_SNAKE_CASE** for constants
- Constants should be `static final` and reside at the top of the class

**Example:**
```
public class AppConfig {
    private static final int MAX_USERS = 100;
}
```

**Annotations**
- Place **annotations** on the line directly before the declaration
- If there are multiple annotations, place them on separate lines

Example:
```
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void saveUser(User user) {
        userRepository.save(user);
    }
}
```

#### 2.4. Code Organization

**Imports**
- Organize imports in the following order:
    1. Static imports
    2. Java standard library imports (`java.`)
    3. Third-party libraries (like `org.springframework`)
    4. Project-specific imports
- Avoid wildcard imports (`import *;`), and prefer importing specific classes

**Error Handling and Exception Names**
- Use descriptive names for exceptions, e.g., `UserNotFoundException`
- Always catch specific exceptions and avoid generic `Exception` unless necessary

Example:
```
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
```

#### 2.5. Source File Structure
- **config:** Configuration classes for application settings using `@Configuration`
- **controller:** RESTful controller classes handling HTTP requests
- **dto:** Data Transfer Objects used for transferring data between layers
- **enums:** Enumerations representing fixed sets of constant values
- **exception:** Custom exceptions and global exception handlers 
- **models:** Data models or entities using `@Entity` that represent domain structure
- **repositories:** Classes responsible for data access and persistence
- **security:** Classes related to application security and authentication
- **service:** Classes encapsulating business logic with `@Service` annotation
- **utils:** Utility classes providing reusable functionality
- **websocket:** 
    - **config:** WebSocket configuration classes
    - **handler:** WebSocket handlers for processing messages
    - **message:** WebSocket message classes
    - **security:** Security configuration for WebSocket endpoints
---

## 📊 Design Concept

This folder contains the essential design documents for the project, including the **Architecture Diagram**, **Entity Relationship Diagram (ERD)** and **Domain Model**. These models provide a clear representation of the system's structure, highlighting the key entities, their relationships, and the overall system architecture.

### 1. 🔹 Architecture Diagram

![system-architecture-diagram](https://github.com/user-attachments/assets/501479f8-5c78-45f3-af7c-e2a843ee449c)
<p align="center">
<a href="https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/design-concept/system-architecture-diagram.png">View full-size Architecture Diagram</a>
</p>

#### 1.1. Architecture Diagram Description

This architecture diagram shows a comprehensive view of the Dutch-Election-Game-Simulation system, which is designed to support a variety of user interactions on mobile and web platforms, with a special focus on gaming and communication functions. The system is built in a multi-tiered format that provides a clear separation of concerns and helps maintain a clean and scalable architecture.

**User Layer**
- **Mobile/Browser:** These interfaces indicate that the application can be accessed on both mobile devices and web browsers, and are critical for students who may switch between smartphones, tablets, and desktops depending on their location and available resources.

**Presentation Layer**
- **Main Functional Interfaces:**
  - **Teacher Player Mode and Student Player Mode:** Serve as role-based interfaces for players, facilitating game interactions and strategies specific to the roles assumed within the simulation.
  - **Chat Function:** Enables real-time communication between players, supporting strategic discussions and in-game alliances, which are key to the interactive nature of the game.

**Application Layer**
- **Teacher/Student Player Operation:** Manages specific operations and actions taken by players during the game, reflecting the dynamic decision-making processes typical in interactive simulations.
- **Communication:** Utilizes RESTful APIs and Sockets for robust data exchange, ensuring real-time updates and synchronization of game states across different clients, ensuring a consistent and fair gaming experience.

**Business Logic Layer Components**
- **Service Communication:**
  - **HTTP:** Facilitates standard web communications for processing requests and responses.
  - **WebSocket:** Supports real-time, bi-directional communication between clients and the server.
  - **WebRTC:** Enables real-time audio and video communications, crucial for interactive gameplay experiences.
- **Basic Components:**
  - **Data Validation:** Ensures that all user inputs and game actions adhere to established rules and are correctly processed.
  - **File Storage:** Manages the storage of game data, ensuring that all game information is securely saved and accessible.
  - **Voice Interface:** Enhances player interaction by providing voice communication capabilities within the game.
- **Service:**
  - **Player State:** Tracks the current conditions and statuses of players within the game environment.
  - **Player Action:** Manages and validates the actions performed by players to ensure they are executed within the game logic.
  - **Chatbox and Voice:** Facilitates communication among players, essential for interactive and collaborative gameplay.
- **Service Management:**
  - **Player State Management:** Oversees tracking and updating of each player's state within the game to reflect their current status and progress.
  - **Player Action Management:** Manages the actions taken by players, ensuring they are accurately reflected and affect the game as intended.
  - **Chatbox and Voice Management:** Handles the functionality and maintenance of communication tools, ensuring reliable and uninterrupted service.

**Infrastructure Layer**
- **Cloud Service:**
  - **Web Service:** Utilizes HTTPS for secure communication, hosting dynamic services that require frequent updates and interactions.
  - **Static Site:** Manages and serves static content which requires high availability and performance.
  - **Common Storage (PostgreSQL):** Utilizes PostgreSQL through JDBC for robust data management, handling complex queries and storage needs efficiently.

#### 1.2. Layer Color Coding

**User Layer**
- **Blue:** Indicates the interface options available to the user, specifically differentiating between mobile and browser access points. This color emphasizes the stickiness points within the system.

**Presentation Layer**
- **Red:** Used for key interactive elements such as teacher player mode, student player mode, chat function, etc. The colors here identify where direct user interaction occurs and is processed.

**Application Layer**
- **Purple:** Indicates operational components, such as "Teacher Player actions" and "Student Player actions," reflecting the processing and execution of game-related tasks.

**Business Logic Layer**
- **Orange:** Represents important communication protocols such as HTTP, WebSocket, and WebRTC, which facilitate data exchange and real-time connectivity and are critical to gameplay.
- **Purple:** Components that handle core services, such as PlayerState, Chatbox, and Voice, as well as PlayerAction.
- **Yellow:** Highlights basic components related to data integrity and player interaction, including data validation, voice interface, and file storage.
- **Light Yellow:** Service management features that oversee service operations, including PlayerState Management, Player Action Management, and Chatbox and Voice Management.

**Infrastructure Layer**
- **Green:** Indicates the basic services and technologies that support the running of the game, such as Web services, Static sites, and public storage solutions (PostgreSQL). This color highlights a robust and secure framework that supports game data and operational integrity.

#### 1.3. Communication Specification

- **Connecting the User Layer to the Presentation Layer:** These lines show the direct interaction between the user interfaces and the presentation components.
- **From the Presentation Layer to the Application Layer:** RESTful APIs and Sockets represent protocols used for communication between the frontend and backend, ensuring that data is consistently synchronized and updated between the client and server.
- **Data Transfer Objects across Application and Business Logic Layers:** Shows the movement of processed data within the application, critical for maintaining game state and player actions.
- **Connecting within the Business Logic Layer to the Infrastructure Layer:** The Business Logic Layer makes extensive use of protocols and connections to interact with the Infrastructure Layer, ensuring efficient data management and secure communication. HTTP is used for dynamic content management and JDBC is used for robust database interaction with PostgreSQL, ensuring efficient real-time data processing and secure game state management.

### 2. 🔹 Domain Model Diagram

![domainModel-diagram](https://github.com/user-attachments/assets/5c44553c-24de-4cf5-8962-1f3222fd15fa)
<p align="center">
<a href="https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/design-concept/domainModel-diagram.png">View full-size Domain Model Diagram</a>
</p>

#### 2.1. Domain Model Description

This domain model represents the structure and relationships within a matrix game. Below is a detailed description of each component and their interactions:

**Objects**

1. **Facilitator**
   - Attributes: `name`, `email`, `password`
   - Description: Represents the facilitator of the game who controls the game flow.

2. **Player**
   - Attributes: `studentId`, `name`
   - Description: Represents a player participating in the game.

3. **Role**
   - Attributes: `roleName`, `description`, `vote`, `smileFace`, `sadFace`
   - Description: Represents a role that a player can take on in the game.

4. **RoleChannel**
   - Attributes: `players`
   - Description: Represents a communication channel for roles.

5. **PublicChannel**
   - Attributes: `players`, `roles`
   - Description: Represents a public communication channel.

6. **Game**
   - Attributes: `roomId`, `capacity`, `gameTime`
   - Description: Represents the game session.

7. **Round**
   - Attributes: `roundTime`
   - Description: Represents a round within the game.

8. **Turn**
   - Attributes: `turnTime`, `turnNumber`
   - Description: Represents a turn within a round.

9. **Action**
   - Attributes: `actionDescription`
   - Description: Represents an action taken during a turn.

10. **Argument**
    - Attributes: `argumentDescription`, `supported`
    - Description: Represents an argument made during the game.

11. **Dice**
    - Attributes: `numOfDice`, `result`
    - Description: Represents dice used in the game.

12. **History**
    - Attributes: `actionHistory`, `argumentHistory`, `communicateHistory`
    - Description: Represents the history of actions, arguments, and communications.

13. **ControlPanel**
    - Description: Represents the control panel used by the facilitator.

**Relationships**

1. **Role**
   - `0..*` have `1` History
   - `1` has `1..*` Player
   - `0..*` give `0..*` Argument
   - `7` in `1` PublicChannel
   - `1` takes `1` Action

2. **Player**
   - `1..*` in `1` RoleChannel

3. **ControlPanel**
   - `1` evaluate `0..*` Argument
   - `1` give happy/sad face `0..7` Role

4. **Game**
   - `1` has `4` Round
   - `1` has `1` Facilitator
   - `1` has `7` Role

5. **Round**
   - `1` has `7` Turn

6. **Turn**
   - `1` has `1` Action

7. **Action**
   - `1` roll `2` Dice
   - `1` has `0..*` Argument

8. **RoleChannel**
   - `1` communicate `0..*` RoleChannel

9. **Facilitator**
   - `1` control `1` ControlPanel

### 3. 🔹 ER Diagram

![er-diagram](https://github.com/user-attachments/assets/c3242b0d-6144-46d0-ade7-3d38623bd36e)
<p align="center">
<a href="https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/artifacts/design-concept/er-diagram.png">View full-size ER Diagram</a>
</p>

#### 3.1. ER Diagram Description

The ERD represents a database designed for a game system. The key entities and relationships are:

**Game**
- Central to the system, with many other entities tied to specific games via `game_id`.
- Each game has related rounds, roles, votes, and faces (which are likely linked to the visual components of the game).

**Background**
- Represents background settings or configurations for the game, with attributes `background_type` and `background_description`.
- It is linked to the `game` entity via a one-to-many relationship, suggesting that multiple games can share the same background.

**Face**
- The elements which facilitator give to roles for extra vote, identified by `face_id`, and linked to `game_id`.
- Has attributes like `role_id`, indicating a connection between roles in the game and their visual representation (`face_type`, `face_count`).

**Round**
- Represents individual game rounds, identified by `round_id` and linked to `game_id`.
- Each round has its own `round_number` and `action` fields, capturing the progression of the game through rounds.

**Argument**
- Captures player arguments or statements made in the game, tied to a specific `round_id` and the overall `game_id`.
- Includes fields for `argument_text` and `argument_type`, possibly indicating the nature and content of arguments used during the rounds.

**Role**
- Defines the roles available in the game, linked to `game_id` and identified by `role_id`.
- Contains a `role_name` and an association with a `background_type`, suggesting that roles may differ depending on the background or game context.

**Vote**
- Records votes cast in the game`from_role_id` to capture the voting dynamics between different roles.
- `vote_count` field could represent the number of votes each role or participant receives during the game.

**User**
- Represents users of the system, linked to the `game` entity, with attributes such as `user_id`, `user_type` (to distinguish between facilitator and student), `email`, and may contain other personal information like `mobile_number`, `username`, and `password`.
- Also includes `role_id` to capture the role that users play within the game.

---

## 🎨 Prototypes

This section presents the prototype designs for the "Terror in Tilburg" project, from conceptual mood boards to detailed high-fidelity interfaces for both tutors and students.

### 1. 🔹 Mood Board

Our mood board is primarily centered around black and red tones, aiming to convey themes of darkness, conspiracy, and deceit. 

<p align="center">
<img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/artifacts/prototypes/high-fidelity/mood_board.png" alt="Mood Board Image">
</p>
<p align="center">
<a href="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/artifacts/prototypes/high-fidelity/mood_board.png">View full-size Mood Board</a>
</p>

#### 1.1. Mood Board Description

At the heart of this mood board are seven logos, each representing a different group. In the top left corner, we've placed four central words that encapsulate the core themes of our game:
- "Tactics"
- "Influence"
- "Terror"
- "Power"

**Key Visual Elements:**
- The image in the middle left symbolizes the theme of elections
- The burning flames in the bottom left evoke a sense of tension, opposition, and conflict
- The figure holding a gun near the center represents the element of terrorism
- The dice symbolize the inherent randomness in the game, as outcomes are determined by the roll of two dice and the arguments made in each round
- The bottom right corner illustrates the theme of political turmoil and its backdrop

**Color Scheme:**
- Red symbolizes violence
- Dark tones signify conspiracy and deceit
- White is used for the text to create a stark contrast against the darker background

*Note: The pictures in the Mood board are generated by AI*   [View Interactive Mood Board](https://miro.com/app/board/uXjVKlEMkG8=/?share_link_id=582651988810)

### 2. 🔹 Low-Fidelity Prototype

The low-fidelity prototype offers a preliminary design of the user interface, focusing on both the tutor and student experiences. These prototypes provide an early look at the layout, navigation, and core interactions within the game, allowing for feedback and adjustments before moving to higher-fidelity designs.

#### 2.1. Tutor Interface

The tutor's interface is designed to facilitate the management of the game, including setting up scenarios, monitoring student participation, and evaluating responses. The layout is intended to be intuitive, ensuring that tutors can easily navigate and control the game environment.

**Prototype Link:** [Figma Prototype - Tutor](https://www.figma.com/proto/SYggOzDujl5BKn1QAtGEaU/Lofi?node-id=3-2&node-type=CANVAS&viewport=318%2C354%2C0.39&t=h1ZNgxCPCTY8bgQP-0&scaling=scale-down&content-scaling=fixed&starting-point-node-id=3%3A2)

#### 2.2. Student Interface

The student's interface is crafted to provide a seamless and engaging experience as they interact with the game. The design prioritizes ease of use, ensuring that students can focus on the content and gameplay without unnecessary distractions.

**Prototype Link:** [Figma Prototype - Student](https://www.figma.com/proto/SYggOzDujl5BKn1QAtGEaU/Lofi?node-id=92-132&node-type=CANVAS&viewport=292%2C369%2C0.05&t=JZLk4HbZR9QtAQ95-0&scaling=scale-down&content-scaling=fixed&starting-point-node-id=92%3A132)

### 3. 🔹 High-Fidelity Prototype

The high-fidelity prototype presents a refined and visually appealing user interface, incorporating elements of the mood board to enhance the design experience. It focuses on optimizing both tutor and student interactions, offering a layout that closely mirrors the final product.

#### 3.1. Tutor Interface

The tutor's interface features intuitive navigation and core gameplay interactions, serving as a valuable tool for gathering feedback during usability tests.

**Prototype Link:** [Figma Prototype - Tutor](https://www.figma.com/proto/Ex3lMbYEiiNuAv4WnU0z5x/hifi?node-id=6-1738&node-type=frame&t=ov4JFrQRVaAkdJGZ-0&scaling=contain&content-scaling=fixed&page-id=0%3A1&starting-point-node-id=6%3A1738)

#### 3.2. Student Interface

The student's interface is designed to provide a seamless and engaging experience, ensuring that students can focus on the content and gameplay without unnecessary distractions.

**Prototype Link:** [Figma Prototype - Student](https://www.figma.com/proto/Ex3lMbYEiiNuAv4WnU0z5x/hifi?node-id=518-6532&node-type=frame&t=ov4JFrQRVaAkdJGZ-0&scaling=min-zoom&content-scaling=fixed&page-id=23%3A3942&starting-point-node-id=453%3A4333)

#### 3.3. Sample Game Data

**Facilitator (Tutor) Data**
- **Login Info**
  - Email Address: kris@facilitator.dec.com
  - Password: 12345678

- **Register Info**
  - Email Address: kris@facilitator.dec.com
  - Name: kris
  - Date of birth: 1995-4-23
  - Mobile number: 0496781394
  - Password: 12345678

- **Room Info**
  - Link: LinkOfRoom.com
  - Room number: 123

- **Game Setup**
  - Argument time: 120s
  - Pros & Cons time: 240s
  - Election time: 240s
  - Total rounds: 3
  - Players limit: 14

**Player (Student) Data**
- **Game Info**
  - Player Name: Kris
  - Pre-set Objectives:
    - Shift to the right
    - Expand your force
    - At least 2 terrorist actions happen
    - Win 2 more smiles
    - At least complete 1 big success action
  - Customised Objective:
    - Weaken the dutch emergency services' force

**Game Process History**

*Hofstadt Network*
- Action: Planned a large-scale attack targeting the Dutch parliament
- Pros:
  - The group has advanced cyber capabilities
  - They have well-established underground networks
- Cons:
  - The government has bolstered its defenses around election time

*The Dutch Coalition Government*
- Action: Implemented emergency laws to counteract terrorism
- Pros:
  - The government has the legal authority and resources
  - They access to international intelligence agencies
- Cons:
  - Rapid deployment of emergency services may overstretch resource

*New Thule*
- Action: Organized a rally to promote nationalist ideologies, targeting disenfranchised voters
- Pros:
  - The group has strong grassroots connections
- Cons:
  - Large gatherings may attract counter-protests or violence

*The Dutch Emergency Service*
- Action: Foiled a terrorist plot planned by Hofstadt Network, preventing a major attack
- Pros:
  - Emergency services are well-equipped and trained to quickly respond to high-level security threats
  - The service has access to real-time intelligence from both local and international sources

**Round 1 Game Data**

*Hofstadt Network*
- Discuss Actions:
  - Action_1: Blowing up the Dutch Senate
  - Action_2: Planned terrorist attacks on the Dutch parliament as well as several strategic targets, including the national airport and nuclear reactors
  - Action_3: Planning to kill several members of the government and parliament
- Determined Action: We are planning a coordinated attack to destabilize the government. Our goal is to incite fear and chaos, weakening the public's trust in the current political system.

*Dutch Government*
- Action_1: Increased police and military presence in high-risk areas, including airports, government buildings, and nuclear facilities

*Saudi Arabia*
- Action_1: Extend oil production cuts to influence global oil prices and exert economic pressure on other nations
- Action_2: Strengthen alliances with other oil-producing countries to coordinate strategies in energy market manipulations

*New Thule*
- Action_1: Organize large-scale nationalist rallies across key Dutch cities, aiming to recruit new members and spread anti-immigration sentiment

*Dutch Emergency Services*
- Action_1: Deploy advanced surveillance technology to monitor key public areas and transportation hubs, ensuring rapid response to any emergencies or threats
- Action_2: Enhance disaster preparedness training for first responders, focusing on scenarios involving terrorism and extreme weather conditions to minimize response time and casualties

*Geert Wilders*
- Action_1: Propose new legislation aimed at tightening immigration controls and enhancing national identity checks

*Russia*
- Action_1: Conduct covert cyber-attacks targeting Dutch government servers and election infrastructure to destabilize the political system and create uncertainty
- Action_2: Provide secret financial and logistical support to far-right groups, including New Thule, to influence the outcome of the elections in favor of a radical shift
- Action_3: Spread disinformation through media channels and social networks to manipulate public opinion, fostering division and distrust in the government

**Sample Chat Data**

- Hofstadt Network: "We are planning a coordinated attack to destabilize the government. Our goal is to incite fear and chaos, weakening the public's trust in the current political system."
- Dutch Government: "We will strengthen security measures across critical infrastructure and intelligence operations to thwart any potential threats, ensuring public safety and preserving order."
- Saudi Arabia: "We will provide covert financial support to Hofstadt Network, indirectly influencing the situation and advancing our strategic interests in the region."

---

## 🏗️ Technologies and Architecture

### 1. 🔹 DevOps

#### 1.1. Version Control System (VCS)

| **Tools**  | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **GitHub** | <li> **Familiarity:** All members of our development team have extensive experience using GitHub. This familiarity ensures that the team can immediately start contributing to the project without the need for additional training or adaptation time. <li> **Collaboration Features:** GitHub's robust collaboration features, including pull requests, code reviews, and issue tracking, are vital for managing our multi-user development environment. These tools enable transparent and efficient collaboration, ensuring that all team members are on the same page throughout the development process. <li> **Cost Consideration:** For public repositories, GitHub is free, and even for private repositories, the free tier offers generous limits that are sufficient for many small to medium-sized projects. This cost-effectiveness is beneficial, especially in the early stages of development, when controlling expenses is crucial. |

#### 1.2. Continuous Integration/Continuous Deployment (CI/CD)

| **Tools**         | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **GitHub Action** | <li> **Native Integration:** Since GitHub Actions is natively integrated into GitHub, it offers unparalleled ease of use when setting up CI/CD workflows directly within the GitHub environment. This tight integration reduces the need for external tools or services, streamlining our development workflow. <li> **Customizable Workflows:** GitHub Actions provides the flexibility to create highly customized workflows using YAML configuration files. This allows us to tailor our CI/CD processes to meet the specific needs of our project, whether it's building, testing, or deploying. <li> **Generous Free Tier:** GitHub Actions offers a generous free tier, especially for public repositories, which is beneficial for controlling costs during the development phase. The pay-as-you-go model ensures that we only incur costs based on actual usage, making it a cost-effective solution. <li> **Continuous Integration and Deployment:** GitHub Actions supports end-to-end CI/CD pipelines, enabling us to automate the entire build, test, and deployment process. This automation helps in maintaining code quality and ensures faster delivery of features and updates.                                                                                                                                                                                                                                                                              |
| **Jenkins**       | <li> **Open-Source:** Jenkins is open-source and free to use, making it a cost-effective choice, especially for projects with limited budgets. This allows us to leverage a powerful CI/CD tool without incurring licensing costs. <li> **Self-Hosting:** Jenkins offers the flexibility to be self-hosted, giving us complete control over the environment, security, and customization. This control is beneficial for projects that require specific infrastructure setups or have strict security requirements. <li> **Integration with GitHub:** Jenkins integrates well with GitHub, allowing us to trigger builds based on GitHub events, such as push or pull requests. This integration ensures that our CI/CD processes remain closely aligned with our version control practices. <li> **Established Tool:** As one of the oldest and most widely used CI/CD tools, Jenkins has a mature ecosystem with extensive community support. This maturity ensures that Jenkins is a reliable and well-understood tool, with a wealth of resources available for troubleshooting and optimization.                                                                                                                                                                                                                                                                                                                                                                          |
| **Travis CI**     | <li> **Cost-Effectiveness:** Travis CI offers free CI/CD services for public repositories, which is ideal for our project if it's open-source. This allows us to implement robust continuous integration and continuous deployment pipelines without incurring additional costs, making it a budget-friendly choice. <li> **Multi-Language Support:** Travis CI supports a broad range of programming languages and environments, making it a versatile choice for our project regardless of the tech stack. This flexibility ensures that we can use Travis CI across different parts of our application, whether front-end, back-end, or other services. <li> **Seamless Integration:** Travis CI integrates smoothly with GitHub, enabling automatic triggering of CI/CD pipelines on pull requests, commits, and merges. This integration keeps our CI/CD process closely aligned with our version control practices, ensuring that code is continuously tested and deployed as part of our standard workflow. <li> **Extensive Community Resources:** The large community surrounding Travis CI provides ample resources, including tutorials, documentation, and forums, which can be invaluable when troubleshooting issues or optimizing our CI/CD pipelines. <li> **Status Checks:** Travis CI can provide status checks on GitHub pull requests, helping us enforce code quality standards by ensuring that all code changes pass the required tests before merging. |

**Team Choice:**
Our team decide to use **Jenkins** as our CI/CD tool, while Jenkins is a free platform and can integrate with GitHub. Consider that our project is a private repository, which would be charged by GitHub Actions. There are also plenty of the documentations on the internet for our team to well-understand the tool. The extensive community support also will be convenient for us when we meet the problems. 


#### 1.3. Containerization and Orchestration

| **Tools**  | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Docker** | <li> **Consistency Across Environments:** Docker ensures that applications run consistently across different environments by packaging everything needed (code, dependencies, etc.) into a single container. This eliminates the "it works on my machine" problem and ensures reliable deployments. <li> **Portability:** Docker containers are highly portable, allowing them to run on any platform that supports Docker, including local machines, on-premise servers, and cloud environments, making it easier to move and scale applications. <li> **Simplified CI/CD Pipelines:** Docker integrates seamlessly with CI/CD tools, enabling consistent and repeatable build and deployment processes, which accelerates development and reduces errors in the delivery pipeline. |

### 2. 🔹 Frontend

#### 2.1. Framework Selection

| **Name**   | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **React**  | <li> **Component-Based Architecture:** React.js allows us to build a modular and reusable component-based UI, which is ideal for managing the complex and dynamic interfaces of a web-based game application. <li> **Performance:** React's virtual DOM efficiently updates the UI, leading to faster rendering times and a smoother user experience, which is critical for a responsive and interactive game. <li> **Large Ecosystem:** React.js has a vast ecosystem of libraries and tools, making it easy to integrate additional functionality such as routing, form handling, and animation, enhancing the development process.                                                                                                                                                                                         |
| **Vue.js** | <li> **Progressive Framework:** Vue.js is a progressive framework that can be incrementally adopted, allowing us to start small and scale up as needed. This flexibility is ideal for gradually building and managing the complex interfaces of a web-based game application. <li> **Reactivity and Performance:** Vue's reactive data binding system ensures that the UI automatically updates in response to data changes, leading to efficient performance and a seamless user experience, which is essential for an interactive game environment. <li> **Flexible Ecosystem:** Vue.js boasts a rich ecosystem of official and third-party libraries, such as Vue Router for navigation and Vuex for state management, which simplifies the integration of essential functionalities and enhances the development process. |

**Team Choice:**
Our team ultimately chose React for this project. While both React and Vue.js are capable of meeting the functional requirements of our web-based game application, the decision was influenced by several factors. As this is a course project at the University of Melbourne, the learning experience is also a key consideration. React is a highly popular framework in Australia, making it a valuable skill for future career opportunities. Additionally, two members of our frontend development team are already familiar with React, which further supports our decision to use it, as it will enable a more efficient and effective development process.

#### 2.2. UI Library

| **Name**        | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Material-UI** | <li> **Component-Rich:** Material-UI is a comprehensive UI component library that provides a wide range of pre-built components based on Google's Material Design principles. This makes it ideal for quickly developing visually appealing and consistent user interfaces without needing to design each component from scratch. The library includes everything from buttons and text fields to complex components like tables and modal dialogs. <li> **Customization:** Material-UI offers extensive customization options, allowing developers to override default styles or create custom themes that align with specific project requirements. This flexibility ensures that your application can have a unique look and feel while still benefiting from the consistency provided by Material Design guidelines. <li> **Responsive Design:** Material-UI includes built-in responsive design features that automatically adjust components based on the screen size, ensuring that your application looks great on any device. This responsiveness is essential for modern web applications that need to perform well on both desktop and mobile platforms. |
| **Ant Design**  | <li> **Comprehensive Ecosystem:** Ant Design is a robust UI framework that provides a rich set of components designed to create enterprise-level applications. With its extensive library, developers can build complex interfaces with components like advanced data tables, forms, and navigation elements, all while maintaining a consistent design language. <li> **Design Consistency:** Ant Design follows a design system that emphasizes uniformity and usability across components. This consistency is particularly beneficial for large projects where multiple developers are involved, as it helps maintain a cohesive look and feel throughout the application. <li> **Internationalization:** Ant Design has strong support for internationalization (i18n), making it easier to develop applications that need to support multiple languages and regions. This feature is crucial for projects with a global user base, as it ensures that the UI can adapt to different languages and cultural nuances without extensive rework.                                                                                                                  |

**Team Choice:**
We decided to use Material-UI as our UI component library. While both Material-UI and Ant Design offer comprehensive sets of components and are capable of meeting the needs of our application, several factors influenced our decision.

Material-UI was chosen primarily because of its strong alignment with Google's Material Design principles, which are widely recognized and appreciated for their focus on usability and aesthetic appeal. This makes it easier for us to create an intuitive and visually consistent user interface that resonates well with users.

Moreover, Material-UI's extensive customization options allow us to tailor the design to fit our project's specific needs without sacrificing the cohesive and polished look provided by the default components. Additionally, the built-in responsive design features of Material-UI ensure that our application will perform well across a variety of devices, which is essential for engaging users on both desktop and mobile platforms.

#### 2.3. State Management

| **Name**              | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **React Context API** | <li> **State Management:** React Context API, a built-in feature of React, is highly effective for managing global state in smaller to medium-sized applications. It allows data to be shared across multiple components without the need for prop drilling, making it ideal for managing global states like user authentication, themes, or language settings. <li> **Simplicity:** As a native part of React, the Context API requires no additional libraries or setup. This built-in simplicity makes it easy to implement and maintain, especially in projects where the state management requirements are not overly complex. <li> **Performance:** While the Context API is not as powerful as Redux for handling complex state changes, it is well-suited for applications that do not require extensive state management. It ensures that components only re-render when necessary, which helps maintain performance in smaller applications. |
| **Redux**             | <li> **State Management:** Redux excels at managing the application state in complex applications. It centralizes the state, making it easier to manage, especially when multiple components need access to the same data, like game states, user actions, and chat messages. <li> **Predictability:** Redux ensures that state changes are predictable and traceable, thanks to its unidirectional data flow and strict structure. This predictability aids in debugging and maintaining the application as it grows. <li> **Scalability:** As the application scales and becomes more complex, Redux provides a scalable solution for state management, preventing common issues related to state handling in large-scale applications.                                                                                                                                                                                                              |

**Team Choice:**
Given the complexity of our matrix game project, which involves multiple players divided into 7 groups, public chat, group chat, and one-on-one communication between groups, along with a facilitator responsible for managing the game flow and vote adjustments, our team has decided to use Redux for state management.

We chose Redux because it excels at handling the complex state management required by our application. With Redux, we can centralize the state, ensuring consistent data across all components, which is crucial for managing the various chat functionalities and player interactions. Additionally, Redux's scalability will allow us to easily expand our application, such as integrating real-time voice communication in the future.

Furthermore, Redux's predictable state changes and traceability will help us maintain and debug the game's rules and processes, ensuring that all state transitions are accurately tracked and easily managed.

In summary, Redux provides the robust state management solution we need to effectively support the complex interactions and dynamic nature of our game, making it the optimal choice for our project.

#### 2.4. Build Tools

| **Name**    | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| ----------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Vite**    | <li> **Development Speed:** Vite is designed for speed, offering instant server start-up and fast hot module replacement (HMR). This is particularly useful in development environments where quick feedback and rapid iteration are essential. Vite's lean configuration and modern architecture allow developers to focus more on coding rather than configuration. <li> **Simplicity:** Vite simplifies the build process with a minimal setup, making it easy to get started. It requires fewer dependencies and has out-of-the-box support for many features that typically require additional configuration in other tools. This simplicity reduces the overhead of managing and maintaining build configurations, making it an ideal choice for developers looking for an efficient and straightforward build tool. <li> **Performance:** Vite optimizes build outputs by generating smaller bundle sizes and leveraging modern JavaScript features. Its performance-oriented architecture, which includes native ES module support, ensures faster loading times in development and production, making it suitable for projects that require high-performance and rapid iteration.                                                                                                                 |
| **Webpack** | <li> **Flexibility:** Webpack is known for its extensive flexibility, allowing developers to configure nearly every aspect of the build process. This is particularly advantageous for complex applications that require specific optimizations, such as custom asset management or advanced code-splitting strategies. Webpack's configuration file provides fine-grained control over the entire build process, making it a powerful tool for large and intricate projects. <li> **Plugin Ecosystem:** Webpack boasts a mature and vast plugin ecosystem, which enables developers to extend its functionality in countless ways. Whether it's optimizing images, handling different file types, or automating repetitive tasks, Webpack's plugins offer robust solutions to a wide range of development needs. This makes Webpack a versatile tool that can adapt to the unique requirements of any project. <li> **Scalability:** As a build tool designed for large-scale applications, Webpack excels in managing complex dependency graphs and optimizing bundle sizes for production. Its advanced features, such as tree-shaking and lazy loading, contribute to better performance and scalability, ensuring that the application remains fast and efficient as it grows in size and complexity. |

**Team Choice:**
After considering the needs of our matrix game project, our team chose Webpack as our primary build tool. Webpack's flexibility and robust ecosystem, along with its default integration in Create React App, make it ideal for our development process. It provides powerful configuration options and supports advanced features like code splitting and lazy loading, ensuring our application is both performant and scalable.

Additionally, using Webpack aligns with industry-standard practices and leverages the extensive community support available. This choice simplifies our setup and allows us to focus more on development, making Webpack the optimal tool for our project.

#### 2.5. Responsive Design

| **Name**         | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Native CSS**   | <li> **Flexibility:** Native CSS offers complete control over the styling of your application, allowing developers to craft custom designs without any framework constraints. This flexibility is particularly beneficial for projects that require unique and highly customized user interfaces, where every detail can be tailored to the specific needs of the project. With native CSS, developers have the freedom to implement advanced styling techniques, such as custom animations and transitions, without being limited by predefined classes or design systems. <li> **Lightweight:** By using native CSS, you avoid the overhead associated with loading additional libraries or frameworks, resulting in a leaner application. This is especially advantageous for projects that require fast load times and optimal performance, as you have full control over which styles are included, reducing unnecessary bloat. <li> **Compatibility:** Native CSS is universally supported across all browsers and devices, ensuring that your application's styles render consistently for all users. This makes it a reliable choice for projects where cross-browser compatibility is critical, as there are no dependencies on third-party frameworks that might have limited support.                                                                                                    |
| **Tailwind CSS** | <li> **Utility-First Design:** Tailwind CSS is a utility-first CSS framework that provides a comprehensive set of predefined classes, enabling developers to build responsive designs directly in their HTML. This approach allows for rapid development, as you can quickly apply styles without leaving the markup. Tailwind's utility classes are highly reusable and consistent, which simplifies the process of creating a cohesive design system across your application. <li> **Customizability:** Tailwind CSS is fully customizable, allowing developers to extend or override the default design system to better fit the specific needs of a project. This makes Tailwind adaptable to a wide range of design requirements, from simple prototypes to complex, large-scale applications. With its configuration file, developers can easily adjust colors, spacing, typography, and other design tokens to create a unique look and feel. <li> **Responsive Design:** Tailwind CSS includes built-in responsive design utilities, making it easy to ensure that your application looks great on any device. By using Tailwind's mobile-first approach, developers can apply responsive styles at different breakpoints with minimal effort. This ensures that the application provides a consistent and optimized user experience across all screen sizes, from smartphones to desktops. |

**Team Choice:**
Our team decided to use native CSS for styling our application. While Tailwind CSS offers a utility-first approach that can speed up development, our team lacks expertise in Tailwind. We found that native CSS provides us with the flexibility and control we need to achieve the same effects that Tailwind offers, without the need to learn a new framework.

By opting for native CSS, we can fully leverage our team's existing skills, allowing us to create highly customized designs tailored to the specific needs of our project. This approach also ensures that our application remains lightweight and free from the overhead of additional libraries. We are confident that with native CSS, we can build a responsive and visually appealing application that meets all our design goals.

#### 2.6. Cross-Browser Compatibility

| **Name**         | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Babel**        | <li> **Modern JavaScript Compatibility:** Babel is an essential tool for ensuring that modern JavaScript code runs smoothly across all browsers, including older ones that do not support the latest ECMAScript standards. By transpiling ES6+ syntax into a more widely supported version, Babel allows developers to write clean, modern JavaScript while maintaining compatibility with legacy browsers. This ensures that features like arrow functions, classes, and template literals work seamlessly, regardless of the browser being used. <li> **Flexibility:** Babel's modular architecture allows developers to customize the compilation process with a variety of plugins and presets. This flexibility enables developers to target specific browsers or environments, ensuring that the compiled code is optimized for the widest possible audience. By integrating Babel into the build process, developers can confidently use the latest JavaScript features, knowing that their code will work across all supported browsers. |
| **Autoprefixer** | <li> **CSS Compatibility:** Autoprefixer is a powerful tool that ensures your CSS is compatible with all major browsers by automatically adding vendor-specific prefixes to CSS properties. This is crucial for ensuring that modern CSS features, like flexbox, grid, and transitions, work consistently across different browsers that may interpret CSS differently. By using Autoprefixer, developers can avoid the tedious and error-prone task of manually adding prefixes, allowing them to focus on writing clean and efficient CSS. <li> **Efficiency:** Autoprefixer uses data from Can I Use to determine which prefixes are necessary for the target browsers, ensuring that only the required prefixes are added. This results in cleaner, more maintainable CSS, without the risk of including unnecessary prefixes that could bloat the stylesheet. By automating this process, Autoprefixer helps maintain cross-browser compatibility while keeping the codebase lean and efficient.                                            |

**Team Choice:**
Our team has decided to use both Babel and Autoprefixer in our project, as they address different aspects of cross-browser compatibility. These tools are not alternatives to each other but rather complementary solutions that ensure our application performs consistently across all major browsers.

Babel is crucial for handling JavaScript compatibility, allowing us to write modern ES6+ code while ensuring that it runs smoothly even in older browsers that do not support the latest JavaScript features. This ensures that our codebase remains clean and maintainable, without sacrificing compatibility.

Autoprefixer focuses on CSS compatibility, automatically adding the necessary vendor prefixes to our styles. This guarantees that modern CSS properties like flexbox and grid work correctly across all browsers, eliminating the need for manual prefixing and reducing the risk of browser-specific issues.

By using both Babel and Autoprefixer, we can confidently develop with the latest web technologies, knowing that our application will deliver a consistent experience for all users, regardless of their browser choice.

#### 2.7. Frontend Testing Tools

| **Name**                  | **Justification**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| ------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Jest**                  | <li> **Flexibility:** Jest is a versatile testing framework that supports a wide range of testing needs, including unit tests, integration tests, and snapshot tests. It is particularly beneficial for React applications, where it seamlessly integrates with the existing ecosystem. Jest's flexibility allows developers to create mock functions, test asynchronous code, and measure code coverage, making it an all-in-one solution for comprehensive testing. <li> **Simplicity:** Jest offers a zero-configuration setup, meaning you can start writing tests without needing to configure complex settings. Its simple and intuitive API makes it easy for developers to write and run tests quickly. Jest also includes built-in tools for mocking, ensuring that your tests are isolated and focused on the behavior of individual components or functions. <li> **Performance:** Jest is designed with performance in mind, featuring parallel test execution and intelligent test runs that only rerun affected tests after code changes. This ensures that your test suite runs efficiently, even as it scales. Additionally, Jest's snapshot testing feature allows developers to capture and compare the output of React components, helping to catch UI regressions early in the development process.                                                                                                      |
| **React Testing Library** | <li> **Behavior-Driven:** React Testing Library focuses on testing the behavior of React components rather than their implementation details. It encourages developers to write tests that simulate real user interactions, ensuring that the components behave correctly in the context of the entire application. This approach leads to tests that are more aligned with how the application is used in practice. <li> **Simplicity:** React Testing Library provides a straightforward API that makes it easy to write tests that are both readable and maintainable. It emphasizes the importance of testing the output and user interactions, rather than the internal structure of components, which helps create more resilient tests. The library's integration with Jest further simplifies the testing process, making it a go-to choice for testing React components. <li> **Maintainability:** By promoting tests that focus on what the user sees and interacts with, React Testing Library produces tests that are less likely to break due to changes in implementation. This results in a test suite that is easier to maintain over time, as it minimizes the need for frequent updates due to minor changes in the codebase. The library's philosophy of testing like a user interacts with the application ensures that your tests remain valuable and relevant throughout the lifecycle of the project. |

**Team Choice:**
Our team decided to use both Jest and React Testing Library for testing our matrix game project. Jest, developed by Facebook, is a widely-used testing framework that comes integrated with Create React App by default. It offers a comprehensive solution for unit tests, integration tests, and snapshot tests, making it ideal for ensuring the reliability of our application.

To complement Jest, we chose React Testing Library to focus on testing the behavior of our React components. React Testing Library encourages testing components from the user's perspective, ensuring that our tests are more aligned with how the application will be used in real scenarios. This combination allows us to leverage the strengths of both tools: Jest's powerful testing capabilities and React Testing Library's user-centric approach.

### 3. 🔹 Backend

#### 3.1. Programming Language

| **Language** | **Justification**                                            |
| ------------ | ------------------------------------------------------------ |
| **JAVA**     | **Maturity and Stability**: Java is a well-established programming language widely used for enterprise-level application development. Its stable ecosystem and extensive libraries support complex game logic and data management needs, ensuring the game's reliability and scalability.<li/>**Cross-Platform Capability**: Java's "write once, run anywhere" feature allows the game to be deployed across different platforms, whether it's Windows, Linux, or macOS, which is crucial for future expansion and broader user reach.<li/>**Performance Optimization**: The Java Virtual Machine (JVM) has been optimized over the years to handle the computational and data processing tasks required by turn-based games, ensuring smooth game operation.<li/>**Security**: Java's built-in security features help prevent common security vulnerabilities, which is particularly important for a game dealing with sensitive election-related information.<li/>**Rich Community Support**: Java has a large developer community, making it easier to find existing solutions, documentation, and support during development, thereby reducing time and costs.<li/>**Strong Proficiency**: Java is a widely-used, object-oriented programming language in which our team excels. Our expertise in Java surpasses that in other languages like C# or Python, enabling us to deliver more efficient and effective solutions. |
| C++          | **High Performance**: C++ provides direct control over low-level memory operations, allowing for efficient resource management and optimization. This performance advantage is crucial for applications requiring high-speed computations and real-time processing, such as game development and system programming.<li/>**Object-Oriented Programming (OOP)**: C++ supports object-oriented programming, enabling encapsulation, inheritance, and polymorphism through classes and objects. OOP enhances code modularity, reusability, and maintainability, making complex systems easier to manage.<li/>**Compatibility**: C++ is compatible with C, allowing the integration of existing C codebases into C++ projects. This compatibility enables developers to leverage C++ features without completely rewriting legacy C code.<li/>**Standard Template Library (STL)**: C++ includes the Standard Template Library, which provides a collection of commonly used data structures (e.g., vectors, lists, sets) and algorithms (e.g., sorting, searching). STL improves development efficiency and reduces the need to write standard data structures and algorithms from scratch. |

**Team Choice:**
Our team decided to use java as programming language. Using Java for our project ensures access to a robust ecosystem, strong performance, and reliable security features. Its platform independence, enterprise support, and extensive community resources make it an ideal choice for developing scalable and maintainable web applications. Java's proven track record in handling complex applications and its integration capabilities further solidify its suitability for the project. Also our team member have better proficiency in terms of java.

#### 3.2. Framework

| **Framework** | **Justification**                                            |
| ------------- | ------------------------------------------------------------ |
| **Spring**    | <li>**Comprehensive Ecosystem:** Spring offers a broad range of modules and tools, such as Spring Boot, Spring Security, and Spring Data, which simplify the development of complex applications.<li>**Dependency Injection:** The framework's dependency injection (DI) mechanism enhances code modularity and testability by managing object creation and dependencies.<li>**Integration Capabilities:** Spring seamlessly integrates with various technologies, including databases, messaging systems, and web services, enabling easy connections and interactions between different components.<li>**Scalability:** It supports the development of scalable applications through features like microservices, distributed system support, and easy configuration management.<li>**Security:** Spring Security provides robust security features to protect applications from common threats and vulnerabilities, ensuring safe and secure application operations. |

#### 3.3. Communication API

| **API**               | **Justification**                                            |
| --------------------- | ------------------------------------------------------------ |
| **RESTful**(frontend) | <li>**Simplicity:** RESTful APIs use standard HTTP methods (GET, POST, PUT, DELETE), making them straightforward and easy to understand for developers.<li>**Scalability:** RESTful APIs are stateless, meaning each request from a client to the server must contain all the information needed to understand and process the request. This statelessness helps in scaling the application more efficiently.<li>**Flexibility:** RESTful APIs allow for flexible data formats, including JSON, XML, and HTML, which makes them adaptable to different client requirements and preferences.<li>**Performance:** By using caching mechanisms, RESTful APIs can improve performance and reduce server load. Responses can be cached to avoid repeated processing of the same requests.<li>**Interoperability:** RESTful APIs are platform-independent and can be used across different platforms and programming languages, promoting interoperability among diverse systems. |
| **MyBatis**(database) | <li>**Simplicity:** MyBatis simplifies database operations by providing a straightforward API to execute SQL statements and map results to Java objects, making it easier for developers to manage complex queries.<li>**Flexibility:** MyBatis allows developers to write SQL queries directly in XML or annotations, offering fine-grained control over SQL execution and database interaction.<li>**Customization:** Unlike ORM frameworks, MyBatis does not impose a strict mapping between database tables and Java objects. This flexibility enables customized SQL queries and better performance tuning.<li>**SQL Mapping:** MyBatis offers powerful SQL mapping capabilities, allowing developers to map complex SQL queries to Java methods and objects efficiently.<li>**Caching:** MyBatis supports built-in caching mechanisms, which can improve performance by reducing the number of database calls for frequently accessed data. |

#### 3.4. Testing Tools

| **Tool**   | **Justification**                                            |
| ---------- | ------------------------------------------------------------ |
| **JUnit**  | <li>**Standardization:** JUnit is a widely accepted standard for unit testing in Java, which helps maintain consistency across different projects and teams.<li>**Ease of Use:** JUnit provides a straightforward API for writing and running tests, making it easy for developers to create and execute test cases.<li>**Integration:** JUnit integrates well with various build tools (like Maven and Gradle) and IDEs (such as Eclipse and IntelliJ IDEA), simplifying test execution and management.<li>**Assertions and Fixtures:** JUnit offers a range of assertions to validate test results and fixtures to set up test environments, improving test reliability and clarity.<li>**Parameterized Tests:** JUnit supports parameterized tests, allowing the same test logic to be executed with different inputs, which helps in testing various scenarios efficiently.<li>**Test Automation:** JUnit supports automated testing, enabling developers to run tests frequently and continuously as part of the development process. |
| **JMeter** | <li>**Open Source:** JMeter is free to use and open-source, allowing for extensive customization and a large community for support and resources.<li>**Comprehensive Testing Capabilities:** Supports performance testing for various types of applications, including web applications, databases, and FTP servers.<li>**User-Friendly Interface:** Provides a graphical user interface (GUI) for creating, running, and analyzing test plans, making it accessible even to users without extensive programming experience.<li>**Extensive Protocol Support:** Supports a wide range of protocols and technologies, including HTTP, HTTPS, JDBC, FTP, JMS, and more.<li>**Extensible:** Offers plugins and extensions that can be added to enhance functionality, such as additional reporting tools, custom samplers, and more. |

**Team Choice**

We decided to combine JUnit with JMeter to performe a more comprehensive testing

**Comprehensive Testing:**

- **JUnit:** Primarily used for unit testing of Java code, ensuring that individual components function correctly.
- **JMeter:** Focuses on performance, load, and stress testing, evaluating how the application performs under different conditions.

**Enhanced Test Coverage:**

- **JUnit:** Ensures that the business logic and functionality of the code are correct.
- **JMeter:** Validates the application's performance, scalability, and ability to handle load, covering aspects not addressed by unit tests.

**Integration Testing:**

- **JUnit:** Can be used to perform integration testing at the code level, ensuring that different components work together as expected.
- **JMeter:** Can test how these integrated components perform under load, providing a complete picture of application behavior.

**Early Detection of Issues:**

- **JUnit:** Identifies functional issues during development, allowing developers to fix them before they escalate.
- **JMeter:** Detects performance bottlenecks and scalability issues, helping to optimize application performance before deployment.

### 3.5. Dependency Management

**Maven** : Maven is a popular project management and build automation tool, primarily used for Java projects. It simplifies the build process, dependency management, documentation, and more. 

**Build Automation:**

- Maven automates the build process, including compilation, testing, packaging, and deployment, streamlining the development workflow.

**Dependency Management:**

- Maven provides a robust dependency management system that automatically downloads and manages project dependencies, reducing the need for manual handling of libraries.

**Project Model:**

- Maven uses a Project Object Model (POM) file, named `pom.xml`, to define the project structure, dependencies, build configuration, and plugins. This file is central to Maven's configuration.

**Standardized Project Structure:**

- Maven promotes a standardized project layout, enhancing maintainability and readability by ensuring that different Maven projects follow the same structure.

**Plugin Support:**

- Maven supports a wide range of plugins that can perform various tasks such as compiling code, generating documentation, running tests, and creating reports. Users can configure and use these plugins as needed.

**Multi-Module Support:**

- Maven supports multi-module projects, allowing the management of large projects with multiple sub-modules. Each sub-module has its own POM file and can depend on other modules.

**Lifecycle Management:**

- Maven defines a build lifecycle with a series of predefined phases (e.g., compile, test, package, install, deploy). Each phase performs specific tasks, ensuring a consistent and ordered build process.

#### 3.6. Database Technology

| **Tool**   | **Justification**                                            |
| ---------- | ------------------------------------------------------------ |
| **PostgreSQL**  | <li>**Reliability and Versatility:**  PostgreSQL is widely regarded as the 'Swiss Army Knife' of databases due to its reliability and extensive feature set. As a robust Relational Database Management System (RDBMS), it provides a solid foundation for managing relational data, which is essential for the structured data needs of our project. PostgreSQL's ACID compliance ensures data integrity, making it a trusted choice for applications requiring high reliability.<li>**Advanced Features:** Beyond its core RDBMS capabilities, PostgreSQL offers a range of advanced features that make it highly adaptable. It can function as a document store, similar to MongoDB, allowing for flexible data handling. Additionally, PostgreSQL can be used as a message broker, a graph database, and even supports extensions for time-series data, full-text search, and Machine Learning analytics. These features provide us with the flexibility to scale and adapt our database solutions as the project grows or as new requirements emerge.<li>**Cost-Effectiveness:** PostgreSQL is open-source and free to use, which aligns with our budget-conscious approach, especially during the early stages of development. This cost-effectiveness allows us to allocate resources to other critical areas of the project while benefiting from a powerful, enterprise-level database system.<li>**Community and Ecosystem:** PostgreSQL has a large, active community, and a rich ecosystem of tools and extensions. This ensures that we have access to continuous updates, security patches, and a wealth of community-driven resources, which can aid in troubleshooting and optimizing our database setup.<li>**Familiarity:**  Our development team is familiar with PostgreSQL, which reduces the learning curve and allows us to leverage its advanced features more effectively. This familiarity ensures that we can quickly integrate PostgreSQL into our development workflow and start utilizing its full potential without significant delays. |
| **Mysql** | <li>**Simplicity and Ease of Use:** MySQL is renowned for its simplicity and ease of use, making it an ideal choice for developers and database administrators alike. Its straightforward installation process, user-friendly interface, and well-documented features allow for quick setup and deployment. This simplicity also translates into ease of maintenance, which is crucial for projects with limited resources or those requiring rapid development cycles.<li>**High Performance:** MySQL is optimized for read-heavy operations and provides excellent performance in scenarios involving complex queries and large-scale data processing. Its ability to handle high-traffic websites and applications with efficiency makes it a preferred choice for many web-based projects. Additionally, MySQL's query cache and indexing options contribute to its overall performance, ensuring fast query execution and data retrieval.<li>**Scalability:** MySQL offers various scalability options, making it suitable for projects that may start small but need to grow over time. It supports vertical scaling by utilizing powerful hardware and horizontal scaling through features like replication and sharding. This scalability ensures that MySQL can handle increasing workloads as the project evolves, accommodating growing data volumes and user demand.<li> |

**Team Choice**
- We chose PostgreSQL for our team because, firstly, PostgreSQL offers a rich set of extensions and supports multiple data types, such as graph databases and document stores, which we may need in future development. Secondly, PostgreSQL provides stronger support for advanced SQL features, making it a more compatible tool for our needs, especially given the current uncertainty around specific development requirements.


---

## 📡 APIs Documentation

This section outlines the WebSocket API endpoints available for real-time communication in our application.

### 1. 🔹 WebSocket Connection Endpoint

#### 1.1. WebSocket Base URL
- URL: `http://localhost:8080/ws`
- Protocol: STOMP over WebSocket
- Description: Clients connect to this endpoint to participate in real-time messaging, join rooms, and send messages.

#### 1.2. Subscribe to Room
**Endpoint: `/topic/room/{roomId}`**

- **Request Type**: STOMP `subscribe()` method
- **Description**: This Websocket topic allows the frontend to **receive messages and updates** related to a specific room. When a room is created or updated, the server will send a message to this topic, and all clients subscribed to it will receive the message. This is useful for real-time updates about the room state (e.g., room creation, game progress).
- **Subscription Endpoint**: Subscribe to the topic `/topic/room/{roomId}` where `{roomId}` is the ID of the room you want to receive updates for.

**Subscribe message body:**

```
{
    "status": 200,
    "type": "join",
    "body": "123"，
    "message": "Player Lolly has join the game."
}
```

| **Parameter** | **Type**      | **Description**                                                                 |
| ------------- | ------------- | ------------------------------------------------------------------------------- |
| `status`      | Integer       | Using Http status code to indicate the status of the request.                   |
| `type`        | String        | The `type` attributes indicates the type of operations of boardcasting message. |
| `body`        | Object/String | The information/operation sent by other player.                                 |
| `message`     | String        | The message descibes the status of the request.                                 |

<span style="color:red"> **Notice: Different operations has different response body, the format of the body and type is written under each endpoint** </span>

### 2. 🔹 Game Management Endpoints

#### 2.1. Create Game
**Endpoint: `/app/create/setup`**

- **Request Type**: STOMP `SEND` method
- **Description**: This endpoint allows the tutor side to create and initialise a game.

**Request Body (JSON):**
```
{
    "numberOfRounds": 4,
    "stateActionDuration": 240,
    "argumentPhaseDuration": 240,
    "electionPhaseDuration": 240
}
```

| **Parameter**           | **Type** | **Description**                                                    |
| ----------------------- | -------- | ------------------------------------------------------------------ |
| `numberOfRounds`        | Integer  | The total number of rounds of the game                             |
| `stateActionDuration`   | Integer  | The time duration for each role to take action during their turns. |
| `argumentPhaseDuration` | Integer  | The time duration for players to add their pros/cons arguments.    |
| `electionPhaseDuration` | Integer  | The time duration for election round.                              |

**Response body:**

| `status` | `type` | `body` | body type | `message`                                 |
| -------- | ------ | ------ | --------- | ----------------------------------------- |
| 201    | "create" | "{roomId}"  | String    | "Room {roomId} has successfully been created." |

### 2.2. Join Room
**Endpoint: `/app/join/{roomId}`**

- **Request Type**: STOMP `SEND` method
- **Description**: This endpoint allows players to **join a room** with roomId.

**Request Body (JSON):**
```
{
    "name": "Lolly",
}
```
   
| **Parameter** | **Type** | **Description**                                                   |
| ------------- | -------- | ----------------------------------------------------------------- |
| `name`        | String   | The name of the player who wants to join the room or choose role. |

**Response body:**

| `status` | `type` | `body`               | body type | `message`                                                    |
| -------- | ------ | -------------------- | --------- | ------------------------------------------------------------ |
| 200      | "join" | "{roomId}"           | String    | "Player {name} has joint the game"                           |
| 400      | "join" | { "name": "{name}" } | Object    | "Player name {name} already exists, please use another name" |
| 404      | "join" | "{roomId}"           | String    | "Room does not exist"                                        |

#### 2.3. Choose Role
**Endpoint: `/app/chooseRole/{roomId}`**

- **Request Type**: STOMP `SEND` method
- **Description**: This endpoint allows players to **choose the role** when they are in the waiting list.

**Request Body (JSON):**
```
{
    "playerName": "Lolly",
    "roleName": "Russia"
}
```
**Parameters:**
   
| **Parameter** | **Type** | **Description**                                                   | **Possible Value**                                                                                                                                                            |
| ------------- | -------- | ----------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `playerName`  | String   | The name of the player who wants to join the room or choose role. | -                                                                                                                                                                             |
| `roleName`    | String   | The role that the player choose to play in the game.              | <li>`Hafstadt Network` <li>`Saudi Arabia` <li>`New Thule` <li>`The Dutch Coalition Government` <li>`The Dutch Emergency Services` <li>`Geert Wilders` <li>`Russia` |

**Response body:**

| `status` | `type` | `body`               | body type | `message`                                                    |
| -------- | ------ | -------------------- | --------- | ------------------------------------------------------------ |
| 200      | "choose role" | { "playerName": "{name}", "roleName": "{role name} } | Object | "Player {player name} has chosen role {role name}!" |
| 400      | "choose role" | { "playerName": "{name}", "roleName": "{role name} } | Object    | "Player name {player name} or Role name {role name} not found " |
| 404      | "choose role" | "{roomId}"           | String    | "Room does not exist" |
