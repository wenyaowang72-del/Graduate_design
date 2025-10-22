# Meetings for DEG

This page serves as a central index for all project meeting notes, organized by type for easy access.  
Meetings are essential for requirement clarification, planning, stakeholder feedback, sprint management, and team collaboration.

---

## 📅 Meeting Types

- [Client Meetings](#-client-meetings)
- [Scrum Meetings](#-scrum-meetings)
- [Supervisor Meetings](#-supervisor-meetings)
- [Team Meetings](#-team-meetings)



## 👤 Client Meetings

Discussions and decisions with the client.  


### 🟦 Client Meeting 1

Time: 06/08/2024, 14:00 - 14:45

**Attendees**
- Team
  - [x] Wenyao Wang
  - [x] Yuxing Huang
  - [x] Yuchen Dong
  - [x] Xinyi Yuan (Kerr)
  - [x] Wenquan Wan
  - [x] Yingyi Luan (Lolly)
  - [x] Sixuan Chen
  - [x] Tongjia Hu
  - [x] Runbing Wang
  - [x] Jiayuan Li
- Supervisor
  - [X] Mingye Li 
- Client
  - [X] Bec Devitt

| Agenda  | Time(min) | Description  | Action   |
| ----- | --- | --- | ----- |
|  The reasons/advantages for playing this game online rather than face to face  |  10  | 1. It's intended as this sort of educational tool, so sort of enabling a bit more of a remote play as well, but still keeping that kind of role playing aspect to it.<br/> 2. It's good to add a chat function.|  |
| Target users and purpose| 5  |1. Target user: predominantly focused on students.<br/> 2. Purpose: It's predominantly an educational tool as a way to test the knowledge that the students have learned through the semester <br/> | Prepare the persona for target user|
| platform | 7 |  Probably a desktop app, about web based should double check with client's supervisor | Waiting for reply |
| Log in or scan QR code  | 10 |Both good.| Discuss the final decision within team(For all)|
| Communicate in real time or chatbox | 4 | It's good to add a chat function if possible | 1.Add the chat function to "should do"|
|Save the current game state   | 6 | It's good to have save function if possible.  |  1.Add the save function to "could do"(For all)|
| Overall visual style  | 5 | Client haven't thought too much about the visual style<br/>| Contact with client more about this when start to implement(For product owner)|
| Usability standards  | 3 | It's good to consider that if possible<br/>| Discuss in the sprint plan meeting(For all)|
| Player facilitator  | 8 | It's good to add timer function<br/>| Consider it in the meeting |
|  Game achievements | 5 | No need for this function since it already have this. |Delete game achievement function|
|  Role name | 5 | Client don't want to change the role name |  |

**recording link:** <br/>
https://drive.google.com/file/d/16UCii5SQASKKuVN2spb4tBylcw5FBpnk/view?usp=sharing

### 🟦 Client Meeting 2

Time: 15/08/2024, 14:00 - 14:45

**Attendees**
- Team
  - [x] Wenyao Wang
  - [x] Yuxing Huang
  - [x] Yuchen Dong
  - [x] Xinyi Yuan (Kerr)
  - [x] Wenquan Wan
  - [x] Yingyi Luan (Lolly)
  - [x] Sixuan Chen
  - [x] Tongjia Hu
  - [x] Runbing Wang
  - [x] Jiayuan Li
- Supervisor
  - [X] Mingye Li 
- Client
  - [X] Bec Devitt

**Agenda**

1. Play the game with client to figure out how the game actually processing
2. Talk about the function may need

**Game Process**

1. We have a facilitator to add votes and negotiate with seven groups. Seven groups are the role student should play: Hofstadt Network, Dutch Government, Saudi Arabia, New Thule, Dutch Emergency Services, Geert Wilders, Russia.
2. Round 1: free argument, start from Hofstadt Network, and end at Russia, the same with every round. Every group rolls the dice one time if larger than one means success. The facilitator makes summary at the end of the round.
3. Round 2: Every group going to have their argument and the others votes for cons and pros, each cons and pros means add one or minus in dice respectively. After the argument rolls dice to see if it works. And facilitator concludes this round.
4. Round 3 & 4: The same with round 2, but in the end of round 4 would be election based on the accumulation of the votes in previous game.

**Functions May Need**

1. Should have navigation in software
2. Can be choices in argument part instead of typing (to be determined)

### 🟦 Client Meeting 3

Time: 09/04/2025, 17:00 - 19:00

**Attendees**

- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li


**Agenda**

1. **Sprint 4 Demonstration**
   - Presented completed features and progress at the end of Sprint 4.
   - Live walkthrough covered the following flow:
     - Login  
     - Team Selection  
     - Objective Setting  
     - Add Actions  
     - Add Pros & Cons  
     - Chat (3 Channels: Public / Private / Team-to-Team)

2. **Implemented Features**
   - ✅ Argument validation: user receives feedback on whether arguments are valid.
   - ✅ Add actions with attached pros and cons (per requirement).
   - ✅ Team objective selection page implemented.
   - ✅ Game state control and dice functionality integrated with backend.
   - ✅ Chat system fully operational with three distinct channels via STOMP/WebSocket.
   - ✅ UI refactor completed across major game interaction pages.
   - ⚙️ Reconnection feature: backend and frontend groundwork prepared.

3. **Client Feedback & Next Steps**
   - Positive reaction to the improved UI and interaction design.
   - Client was pleased with current features and structure.
   - Inquired about upcoming implementations for:
     - Election process and result display
     - Teacher-facing interface pages
   - Proposed: next session to be **an in-person walkthrough** after the mid-semester break (date to be confirmed).


**Discussion**

- **Feature Achievements (Sprint 4):**
  - All user stories planned for Sprint 4 were completed on time.
  - Major tasks closed on GitHub include:
    - `Game Page – Add Actions` (#35)
    - `Game Page – Add Arguments` (#34)
    - `Store Round in Redux` (#39)
    - `Implement Set Objectives Page` (#33)
    - `Chat Function` (#38)
    - `Argument Function` (#42)
    - `Action Function` (#44)
    - `Frontend UI Refactor` (#32)
    - `Backend Refactor + Unit Test Foundation` (#37, #41)
  - UI improvements enhanced clarity and user interaction per mentor suggestions.
  - WebSocket-based chat supports synchronized messaging across public, private, and team channels.
  - Though not fully implemented, the **disconnection-reconnection** feature's architecture is now established.

- **Demonstrated Flow Recap:**
  1. **Login**
  2. **Team Selection**
  3. **Objective Setting**
  4. **Add Actions**
  5. **Add Pros & Cons**
  6. **Three-Way Chat System**

- **Not Yet Implemented (Scheduled for Future Sprints):**
  - Election result display
  - Score calculation and display
  - Teacher-side management view

- **Client Comments:**
  - 👍 Very satisfied with completed features and progress.
  - 💡 Asked for an ETA on pending pages and teacher interface.
  - 📅 Suggested next client session be held face-to-face in a classroom after the mid-semester break.

---

## 🏃 Scrum Meetings

Sprint planning, review, and retrospective meetings.  


### 🟩 Sprint 1

#### 📝 Sprint Planning

**Sprint Number:** 1  
**Sprint Duration:** 2 August - 31 August

**Attendees**

- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Backlog**
- Requirement elicitation
- Organize project background with more details 
- Draw the motivational model
- Decide epics
- Develop user stories

**Sprint goal**
- Refinement of the project background
- Completion of requirements

**Tasks**

| ID | User Story / Task Description          | Priority | Assignee                      | Est. Effort (Story Points) | Due Date | Dependencies |
|----|---------------------------------------|----------|-------------------------------|----------------------------|----------|--------------|
| 1  | Question for client                   | High     | Team                          | 3                          | 4 Aug    |              |
| 2  | Requirement elicitation               | High     | Team                          | 3                          | 4 Aug    |              |
| 3  | Draft persona                         | High     | Runbing, Jiayuan, Wenquan     | 3                          | 8 Aug    |              |
| 4  | Finalize persona                      | High     | Runbing, Jiayuan, Wenquan     | 3                          | 12 Aug   | 3            |
| 5  | Draft motivational model (who/do/be/feel) | High | Yingyi Luan, Xinyi Yuan, Tongjia Hu, Yuchen Dong, Yuxing Huang, Wenyao Wang, Sixuan Chen | 5 | 8 Aug    |              |
| 6  | Finalize motivational model with diagram | High  | Yingyi Luan, Xinyi Yuan, Tongjia Hu, Yuchen Dong, Yuxing Huang, Wenyao Wang, Sixuan Chen                         | 5                          | 12 Aug   | 5            |
| 7  | First version of epics and user stories | High  | Team                          | 13                         | 23 Aug   |              |
| 8  | Final version of epics and user stories | High  | Team                          | 13                         | 31 Aug   | 7            |

**Timeline**

<img width="1506" alt="timeline" src="https://github.com/user-attachments/assets/57491056-bf37-4182-8bb6-45334729b899" />

**Daily Stand-up Schedule**
- **Time:** every Monday, Wednesday and Friday at 2:00 p.m.
- **Location:** Stand-up-meeting channel on Slack

**Stand-up Questions:**
1. What have you done since xxx?
2. What will you do today?
3. Anything blocking your progress?

**Review & Retrospective**
- **Sprint Review Date & Time:** 31 August
- **Agenda:**
  - Review of sprint goals and outcomes
  - Stakeholder feedback

- **Sprint Retrospective Date & Time:** 31 August
- **Agenda:**
  - What went well?
  - What didn’t go well?
  - What can we improve?

---

#### 📝 Sprint Retrospective

**Sprint Number:** 1  
**Sprint Duration:** 2 August - 31 August  
**Date:** 31 August  
**Facilitator:** Xinyi Yuan  

**Attendees:**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**1. Review Sprint Goals**
- Refinement of the project background
- Completion of requirements

**2. What Went Well**
- Good collaboration, efficient communication, positive attitude, and timely completion of tasks.
- Preparing a meeting agenda in advance, which led to highly efficient meetings.

**3. What Didn’t Go Well**
- Due to unclear project requirements, the plan for Sprint 1 lacked specificity and detail. Many tasks were added and refined during progress.

**4. What Could Be Improved**
- Create clearer and more detailed plans with well-defined tasks.
- Improve task breakdown and estimation of effort (story points).
- Enhance the delegation of responsibilities among team members.

---

### 🟦 Sprint 2

#### 📝 Sprint Planning

**Sprint Number:** 2  
**Sprint Duration:** 1 Sep - 20 Sep

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Sprint Goal**
- Develop the high-fidelity prototype and conduct usability testing.
- Complete the domain, ER, and architecture diagrams.
- Set up the frontend, backend, and database environment.
- Establish coding standards and prepare data samples.

**Tasks**

| ID | Task Description                             | Priority | Est. Effort (Story Points) | Dependencies |
|----|----------------------------------------------|----------|----------------------------|--------------|
| 1  | Develop High-Fidelity Prototype              | High     | 13                         |              |
| 2  | Conduct Usability Test                       | High     | 5                          | 1            |
| 3  | Create Domain Diagram                        | High     | 3                          |              |
| 4  | Create ER Diagram                            | High     | 5                          | 3            |
| 5  | Create Architecture Diagram                  | High     | 3                          |              |
| 6  | Setup Frontend, Backend, and Database Env    | Medium   | 2                          |              |
| 7  | Establish Coding Standards                   | Medium   | 3                          |              |
| 8  | Prepare Data Samples                         | Medium   | 3                          |              |

**Timeline**

<img width="1203" alt="timeline" src="https://github.com/user-attachments/assets/c6faaa8b-9dd0-4218-8db4-290e55ea956e" />

**Daily Stand-up Schedule**
- **Time:** every Monday, Wednesday, and Friday at 2:00 p.m.
- **Location:** Stand-up-meeting channel on Slack

**Stand-up Questions:**
1. What have you done since the last meeting?
2. What will you do today?
3. Is there anything blocking your progress?

**Review & Retrospective**
- **Sprint Review Agenda:**
  - Review of sprint goals and outcomes
  - Stakeholder feedback

- **Sprint Retrospective Agenda:**
  - What went well?
  - What didn’t go well?
  - What can we improve?

---

#### 📝 Sprint Retrospective

**Sprint Number:** 2  
**Sprint Duration:** 1 September - 30 September  
**Date:** 30 September  
**Facilitator:** Xinyi Yuan  

**Attendees:**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**1. Review Sprint Goals**
- The primary objective of this sprint was to complete the foundational setup for the project, including:
  - Designing the product prototype.
  - Developing the architecture diagram, domain models, and ER diagrams.
  - Preparing all necessary development environments and resources to begin implementation.

**2. What Went Well**
- **Strong Collaboration:** The team worked well together, maintaining clear communication and supporting each other in task completion.
- **Well-Defined Plan:** Sprint goals were clear and well-understood, allowing tasks to be completed on time.
- **Proactive Meetings:** We ensured all meetings were well-organized with agendas prepared in advance, leading to effective discussions and decision-making.
- **Timely Task Completion:** Every task related to the prototype and architecture was delivered on time, keeping us on track.

**3. What Didn’t Go Well**
- **Client Availability:** Our client frequently had last-minute conflicts that led to canceled meetings. This affected our ability to get feedback and make timely decisions on certain requirements.
- **Risk Management:** We lacked a contingency plan when client meetings were delayed or canceled, leading to some uncertainty in decision-making.

**4. What Could Be Improved**
- **Risk Mitigation:** Implement alternative plans or backup strategies when key stakeholders are unavailable. This could include preparing written feedback requests in advance or assigning a proxy for decisions.
- **Client Communication:** Encourage better alignment with the client’s schedule, potentially by setting fixed meeting times in advance and securing commitment.
- **Better Task Breakdown:** While we had a solid plan, breaking tasks into smaller, more manageable units could have allowed for better tracking and more accurate estimations.

**5. Action Items for Next Sprint**
- Develop a risk management strategy for potential client unavailability.
- Make a detailed plan for the development sequence of user stories once coding begins, ensuring tasks are prioritized and assigned effectively.

---

### 🟧 Sprint 3

#### 📝 Sprint Planning

**Sprint Number**: 3  
**Sprint Duration**: 30 Sep - 17 Oct

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Tongjia Hu
- [x] Runbing Wang

**Sprint Goal**
- Complete student-side core features (excluding the chat function)

**Milestones**
- **[back-end] Core Models**: Complete the models class in reference to the domain model.
- **[back-end] Game Entry & Setup API**: Implement room, role, and objectives APIs.
- **[back-end] Game Action APIs**: Develop and test key game actions like End Turn and Dice Roll.
- **[front-end] Router and Layout Setup**: Set up routing and overall layout for the front-end.
- **[front-end] Game Entry & Setup Pages**: Create front-end pages for room number input, role selection, and objectives setting.
- **[front-end] Game Action Features**: Ensure front-end features are in sync with the back-end, covering end-turn, dice roll, input actions, and voting functionality.

**Timeline**
- **Front-end Router and Layout Setup**: Sep 30 - Oct 3, 2024
- **Back-end Core Models**: Sep 30 - Oct 3, 2024
<img width="2547" alt="timeline_1" src="https://github.com/user-attachments/assets/b1b37d9c-b2b1-445f-a3aa-97bc803eb8b3" />

- **Front-end Entry & Setup Pages**: Oct 4 - Oct 10, 2024
- **Back-end Game Entry and Setup API**: Oct 3 - Oct 10, 2024
<img width="2552" alt="timeline_2" src="https://github.com/user-attachments/assets/80ec4c7d-43e1-48d0-bae7-a34fbd1e8f23" />

- **Front-end Game Action Features**: Oct 10 - Oct 17, 2024
- **Back-end Game Action APIs**: Oct 11 - Oct 24, 2024
<img width="2546" alt="timeline_3" src="https://github.com/user-attachments/assets/16f52b95-f79a-4b75-964d-7c79aa4a28b1" />

**Tasks (Sorted by Milestone Timeline)**

| ID  | Task Description                               | Est. Effort (Story Points) | Assignees                                                   | Milestone                            |
| --- | ---------------------------------------------- | -------------------------- | ----------------------------------------------------------- | ------------------------------------ |
| 1   | Build User-related models                      | 3                          | Tongjia Hu                                                  | [back-end] Core Models               |
| 2   | Build Game-related models                      | 3                          | Lolly Luan                                                  | [back-end] Core Models               |
| 3   | Build Control-related models                   | 3                          | Wenyao Wang, Yuxin Huang                                    | [back-end] Core Models               |
| 4   | Set up routing for all pages                   | 1                          | Runbing Wang                                                | [front-end] Router and Layout Setup  |
| 5   | Create overall layout                          | 5                          | Jiayuan Li, Kerr Yuan, Nick Dong, Sixuan Chen, Wenquan Wang | [front-end] Router and Layout Setup  |
| 6   | Implement API for room number in backend       | 3                          | TBD                                                         | [back-end] Game Entry & Setup API    |
| 7   | Implement Role Selection API                   | 3                          | TBD                                                         | [back-end] Game Entry & Setup API    |
| 8   | Implement Objectives Setting API               | 5                          | TBD                                                         | [back-end] Game Entry & Setup API    |
| 9   | Room number input page                         | 1                          | TBD                                                         | [front-end] Game Entry & Setup Pages |
| 10  | Role selection page                            | 3                          | TBD                                                         | [front-end] Game Entry & Setup Pages |
| 11  | Objectives setting page                        | 5                          | TBD                                                         | [front-end] Game Entry & Setup Pages |
| 12  | Implement "End Turn" action API                | 3                          | TBD                                                         | [back-end] Game Action APIs          |
| 13  | Implement Dice Roll functionality API          | 3                          | TBD                                                         | [back-end] Game Action APIs          |
| 14  | Implement Action Input handling API            | 3                          | TBD                                                         | [back-end] Game Action APIs          |
| 15  | Implement Argument Input handling API          | 5                          | TBD                                                         | [back-end] Game Action APIs          |
| 16  | Implement Voting functionality API             | 3                          | TBD                                                         | [back-end] Game Action APIs          |
| 17  | Develop "End Turn" button on front-end         | 1                          | TBD                                                         | [front-end] Game Action Features     |
| 18  | Develop Dice Roll functionality on front-end   | 3                          | TBD                                                         | [front-end] Game Action Features     |
| 19  | Implement Action Input handling on front-end   | 3                          | TBD                                                         | [front-end] Game Action Features     |
| 20  | Implement Argument Input handling on front-end | 5                          | TBD                                                         | [front-end] Game Action Features     |
| 21  | Implement Voting functionality on front-end    | 3                          | TBD                                                         | [front-end] Game Action Features     |

**Daily Stand-up Schedule**
- **Time**: Every Monday, Wednesday, and Friday at 10:00 a.m.
- **Location**: Stand-up-meeting channel on Slack

**Stand-up Questions**:

- What have you done since the last meeting?
- What will you do today?
- Is there anything blocking your progress?

**Review & Retrospective**

**Sprint Review Agenda**:
- Review of sprint goals and outcomes.
- Stakeholder feedback.

**Sprint Retrospective Agenda**:
- What went well?
- What didn’t go well?
- What can we improve?

---

#### 📝 Sprint Retrospective

**Sprint Number:** 3  
**Sprint Duration:** 30 September - 24 October  
**Date:** 24 October  
**Facilitator:** Xinyi Yuan  

**Attendees:**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**1. Review Sprint Goals**
- Complete core models in the backend based on the domain model.
- Implement key game entry, setup, and action APIs.
- Set up routing, layout, core game entry, and action features on the front end.

**2. What Went Well**
- **Effective Task Distribution:** Tasks were well assigned, aligning with each member's strengths, leading to efficient task completion.
- **Good Progress on API Development:** The team completed key APIs for room setup, role selection, and game actions on time, ensuring smooth integration with front-end features.
- **Clear Communication:** Regular stand-ups on Slack allowed the team to stay aligned, with clear updates and resolutions for blockers.

**3. What Didn’t Go Well**
- **Underestimated Complexity of Front-End Layout:** The front-end layout setup took longer than expected, impacting the timeline for subsequent tasks.
- **Coordination Issues in Action APIs:** Some dependencies between APIs and front-end features weren’t fully accounted for, causing delays.

**4. What Could Be Improved**
- **Requirement Gathering:** Ensure requirements are thoroughly reviewed and confirmed before beginning implementation to minimize rework.
- **Enhanced Time Estimation:** Improve estimation for front-end tasks by breaking down the layout and UI components more granularly.
- **Dependency Tracking:** Increase visibility on dependencies between front-end and back-end features, potentially using a task board to track dependencies more clearly.

**5. Action Items for Next Sprint**
- Conduct a requirements review meeting before starting development for Sprint 4.
- Break down front-end layout tasks into smaller units for better estimation and tracking.
- Implement a dependency tracking board or system to ensure clear front-end and back-end dependencies.

---

### 🟨 Sprint 4

#### 📝 Sprint Planning

**Sprint Number**: 4  
**Sprint Date**: March 11, 2025

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Sixuan Chen
- [x] Jiayuan Li

**Sprint Goal**
- Complete full front-end and back-end integration for key game features.

**Milestones**
1. **Public Channel** - Implement and connect front-end and back-end.
2. **Action System** - Implement and connect front-end and back-end.
3. **Pros & Cons Summary** - Implement and connect front-end and back-end.

**Tasks (Sorted by Milestone Timeline)**

**Back-end Tasks**

| ID  | Task Description             | Est. Effort (Story Points) | Assignees       | Milestone      |
| --- | ---------------------------- | -------------------------- | --------------- | -------------- |
| 1   | Implement Public Channel API | 8                          | Lolly & Tongjia | Public Channel |
| 2   | Implement Action API         | 3                          | Wenyao          | Action System  |
| 3   | Implement Pros & Cons API    | 3                          | Yuxing          | Pros & Cons    |

**Front-end Tasks**

| ID  | Task Description               | Est. Effort (Story Points) | Assignees        | Milestone       |
| --- | ------------------------------ | -------------------------- | ---------------- | --------------- |
| 4   | Standardize CSS & Router Setup | 8                          | Yuchen & Xinyi   | UI/UX & Routing |
| 5   | Implement Action UI            | 3                          | Runbing          | Action System   |
| 6   | Implement Public Channel UI    | 8                          | Wenquan & Sixuan | Public Channel  |
| 7   | Implement Pros & Cons UI       | 3                          | Jiayuan          | Pros & Cons     |

**Daily Stand-up Schedule**
- **Time**: Every Monday, Wednesday, and Friday at 10:00 a.m.
- **Location**: Stand-up-meeting channel on Slack

**Stand-up Questions**:

1. What have you done since the last meeting?
2. What will you do today?
3. Is there anything blocking your progress?

**Review & Retrospective**

**Sprint Review Agenda**:
- Review of sprint goals and outcomes.
- Stakeholder feedback.

**Sprint Retrospective Agenda**:
- What went well?
- What didn’t go well?
- What can we improve?

---

#### 📝 Sprint Retrospective

**Sprint Number:** 4  
**Sprint Duration:** 10 March - 31 March  
**Date:** 1 April  
**Facilitator:** Xinyi Yuan  
**Attendees:** All

**1. Review Sprint Goals**
- **Backend Development:** Completed key API endpoints and database structures to support game setup and in-room interactions.  
- **Frontend Development:** Implemented UI components and interactions for room creation, role selection, setting objectives, and in-room actions.  
- **Full-Stack Integration:** Successfully connected frontend and backend for the following features:  
  - **Create/Join Room**  
  - **Choose Role**  
  - **Set Objectives**  
  - **Room Page** (actions, arguments, chat)  
- **Testing:** Developed JUnit tests to cover all completed backend functionalities.

**2. What Went Well**
- **Improved Communication:** Team members communicated more frequently, leading to better alignment and quicker issue resolution.

**3. What Didn’t Go Well**
- **Increased Complexity:** Some tasks turned out to be more complex than expected, leading to delays in certain components.  
- **Integration Challenges:** Issues in frontend-backend integration slowed down development progress.  
- **Communication Gaps:** Misalignment between frontend and backend teams caused inefficiencies in implementation.  
- **Delayed Components:**  
  - Action/arguments modifications (addition/removal)  
  - Set Objective chat box  
  - Game page chat box (minor bug)  
  - Some backend JUnit tests failed  

**4. What Could Be Improved**
- **Better Task Estimation:** Some components, such as action/arguments modifications and chat boxes, took longer than expected. Breaking tasks into smaller, more manageable pieces could help with better estimation.  
- **Improved Frontend-Backend Coordination:** Earlier API discussions and testing could reduce integration delays.  
- **Enhanced Testing Process:** Some backend JUnit tests failed. Strengthening test coverage and running early-stage tests can help detect issues sooner.  
- **More Structured Communication:** Addressing misalignment between frontend and backend teams through more structured discussions or clearer API documentation.  

**5. Action Items for Next Sprint**
- Conduct an **API alignment meeting** at the beginning of Sprint 5 to improve frontend-backend coordination.  
- Break down frontend layout and interaction tasks into **smaller sub-tasks** for better estimation.  
- Run **early-stage JUnit tests** to catch failures sooner.  
- Establish **a clearer dependency tracking system** to monitor frontend-backend dependencies and avoid last-minute surprises.

---

### 🟪 Sprint 5

#### 📝 Sprint Planning

**Sprint Number**: 5  
**Sprint Date**: April 1, 2025

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Sixuan Chen
- [x] Jiayuan Li

**Sprint Goal**
- Finalize and polish all key in-game interaction features.
- Improve system robustness with reconnection logic and CI/CD.
- Ensure feature completeness for upcoming testing and delivery.

**Milestones**
1. **Game Interaction** – Add feedback UI, score display, voting, and action validation.
2. **Game Infrastructure** – Implement game state control, countdown, and reconnection support.
3. **Quality & Stability** – Refactor tests and set up CI/CD pipeline.

**Tasks (Sorted by Milestone Timeline)**

**Game Interaction Tasks**

| ID  | Task Description                        | Est. Effort (Story Points) | Assignees         | Due Date |
| --- | --------------------------------------- | -------------------------- | ----------------- | -------- |
| 1   | Give/display valid or not to argument   | 1                          | Jiayuan / Yuxin   | 9/4      |
| 2   | Display score                           | 1                          | Jiayuan           | 9/4      |
| 3   | Dice for action - send to backend       | 3                          | Yuchen            | 9/4      |
| 4   | Calculate score by system and broadcast | 1                          | Yuxin             | 9/4      |
| 5   | Display smile/sad face for each role    | 3                          | Wenquan / Tongjia | 9/4      |
| 6   | Display election UI                     | 5                          | Sixuan / Tongjia  | 16/4     |

**Game Infrastructure Tasks**

| ID  | Task Description     | Est. Effort (Story Points) | Assignees | Due Date |
| --- | -------------------- | -------------------------- | --------- | -------- |
| 7   | Game state control   | 2                          | Xinyi     | 9/4      |
| 8   | Display history      | 5                          | TBD       | 16/4     |
| 9   | Display countdown    | 3                          | TBD       | 16/4     |
| 10  | Reconnection support | 5                          | Yuchen    | 16/4     |

**Quality & DevOps Tasks**

| ID  | Task Description      | Est. Effort | Assignees | Due Date |
| --- | --------------------- | ----------- | --------- | -------- |
| 11  | Refactor unit tests   | 3           | Wenyao    | 9/4      |
| 12  | Set up CI/CD pipeline | 5           | Lolly     | 11/4     |

**Daily Stand-up Schedule**
- **Time**: Every Tuesday & Thursday.
- **Location**: Stand-up-meeting channel on Slack

**Stand-up Questions**:

1. What have you done since the last meeting?
2. What will you do today?
3. Is there anything blocking your progress?

**Review & Retrospective**

**Sprint Review Agenda**:
- Demo of each completed interaction feature
- Stakeholder feedback and open discussion

**Sprint Retrospective Agenda**:
- What went well?
- What didn’t go well?
- What can we improve?

---



## 👨‍🏫 Supervisor Meetings

Regular feedback, project guidance, and milestone reviews with the academic supervisor.


### Supervisor Meeting 1

Time: 01/08/2024, 17:15 - 20:15

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Agenda**

1. Project Overview
2. Self-Introduction
3. Contact Information & Work Tools Setup
4. Sprint Planning

**Discussion and Decisions**

**1. Project Overview**
Brief discussion of the project and its objectives.

**2. Team Roles**
Assignment of team roles and responsibilities. (Detailed in team meeting 1)

**3. Stand-up Meeting**
Stand-up meetings will be held on Mondays, Wednesdays, and Fridays in the Slack `stand-up-meeting` channel to quickly summarize past work and plan the next steps (starting from 5th Aug).

**4. Github Home Page**
- Background: Introduction to the project background.
- Team Members & Roles: Each member’s name, email, photo, and role within the team.
- Client/Stakeholder Email
- Sprint Plan
- Stage & Changes: Discuss the stages of the project and any anticipated changes.

**5. Sprint timeline**

**Sprint 1: Architecture (End of August)**
- QA for client: Read documents and organize questions - Due 4th Aug.
- Tools: Set up GitHub and project management software.
- Sprint Planning: Finalize the plan for each sprint。
- Requirements: Develop epics & user stories.

**Sprint 2: Based on User Stories**
- ER Diagram: Design domain models, sequential model (if needed), etc.
- Acceptance Criteria: Establish acceptance criteria.
- Structure: Outline project development structure.

**Sprint 3: Functional Code**
- Usable Code: Ensure the code is functional (partial functionality).
- Acceptance Tests: Conduct acceptance tests for each epic.
- Pass/Fail: Record results and reflect on outcomes.

**6. Communication**
Discuss the communication plan with clients and stakeholders.

**Next Meeting**
08/08/2024, 17:15 - 20:15

---

### Supervisor Meeting 2

Time: 8/08/2024, 17:15 - 20:15

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Agenda**

1. Sprint 1,2,3 Planning
2. Partial Function Discussion
3. Testing Discussion

**Discussion and Decisions**

**1. Sprint 1,2,3 Planning**

**Sprint 1:**
  1. motivation model (Need explanation)
  2. persona (Need explanation, such as the relation between different people club)
  3. ER diagram
  4. usecase
  5. userstory
  6. technology (need justification)
  7. low-fi prototype

**Sprint 2:**
  1. class design
  2. decide coding criteria
  3. high-fi prototype

**Sprint 3:**
  1. coding (focus more on frontend)
  2. CI CD

**2. Partial Function Discussion**
1. Whether need login function (related with save function, must needed if save function needed)
2. Whether need save function (preferably needed)

**3. Testing discussion**
1. Need code review
2. Need acceptance test (screenshot needed)
3. Need code test
4. mock data
5. exhausted testing (test as more scenarios as possible)
6. backend blackbox testing

**Next Meeting**
08/15/2024, 17:15 - 20:15

---

### Supervisor Meeting 3

Time: 8/15/2024, 17:15 - 20:15

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Agenda**

1. Talk about previous user stories
2. Check if changes were needed in Motivation model and persona
3. Discuss the function client mentioned

**Discussion and Decisions**

**1. Previous user stories**
- Explain why must have/should have, add justification
- Polish non-functional

**2. Changes on Motivation model and persona**
- Change Motivation model based on persona
- Add word represented by.. in persona
- Add descriptions: persona profile generated by AI.

**3. The mentioned function**
- Software should play a guiding role
- May need choice in speaking round instead of typing

**Next Meeting**
08/22/2024, 17:15 - 20:15

---

### Supervisor Meeting 4

Time: 08/22/2024, 17:15 - 20:15

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Agenda**

1. Review the final version of user stories
2. Discuss the next steps

**Discussion and Decisions**

**1. Reviewing User Stories**
- Made some minor adjustments

**2. Changes to the Motivational Model**
- Based on Leon's feedback, due to the complexity of our motivational model diagram, we will divide it into smaller sections for display.
- Based on Mingye's feedback, we added descriptions for the "be and feel" aspects in the motivational model.

**3. Next Steps**
- Tasks for next week:
  - Low-fidelity prototype 
  - Mood board 
  - Technique justification
- There will be a client meeting and acceptance test after Sprint 1.

**Next Meeting**
Date: 08/29/2024  
Time: 17:15 - 20:15

---

### Supervisor Meeting 5

Time: 29/08/2024, 17:15 - 19:30

**Attendees**
- [x] Wenyao Wang
- [x] Yuxing Huang
- [x] Yuchen Dong
- [x] Xinyi Yuan (Kerr)
- [x] Wenquan Wan
- [x] Yingyi Luan (Lolly)
- [x] Sixuan Chen
- [x] Tongjia Hu
- [x] Runbing Wang
- [x] Jiayuan Li

**Agenda**

1. Go through last week progress
2. Presentation

**Discussion and Decisions**

**Weekly Progress**

- Show the technologies justification.
- Show the low-fidelity prototype.
- Show the mood board.

**Plan for next stage**

- High-fidelity
- Usability test
- Domain diagram
- ER diagram
- Architecture diagram
- Setup frontend & backend and database
- Coding standard

**Questions**

- In which stage we should do usability test with clients?
  - Usability test with client after complete high-fidelity prototype.
  - Discuss with client what we've missing in the low-fidelity prototype next week.

---

## 👥 Team Meetings

### 📅 2024


### Team Meeting 1

**Date:** 01/08/2024  
**Time:** 17:15 – 20:15  
**Attendees:** All team members

**Agenda**

- Decide team roles
- Decide communication channel
- Decide weekly meeting time
- Decide tools

**Discussion**

**Team Roles:**
- Product Owner: Wenyao Wang
- Scrum Master: Xinyi Yuan (Kerr)
- Design Lead: Runbing Wang
- Quality Assurance: Yuxing Huang, Sixuan Chen
- Architecture: Tongjia Hu
- Development Lead: Yingyi Luan
- UI Design: Wenquan Wan
- Testing: Jiayuan Li
- UX Design: Yuchen Dong

**Tasks:**
- [ ] Prepare questions for the client – everyone
- [ ] Contact the client – Wenyao Wang
- [ ] Setup GitHub homepage – Wenyao Wang
- [ ] Sprint planning – Kerr & Lolly

---

### Team Meeting 2

**Date:** 04/08/2024  
**Time:** 14:00 – 16:00  
**Attendees:** All team members

**1. Task Assignment**

- Meeting Minutes: Tongjia Hu
- Client Communication: Wenyao Wang
- Jira Management: Xinyi Yuan
- Persona Creation: Runbing Wang, Jiayuan Li, Wenquan Wan
- Motivation Model (Who/Do/Be/Feel): Yuchen Dong, Xinyi Yuan, Tongjia Hu, Yuxing Huang, Sixuan Chen, Wenyao Wang, Yingyi Luan

**2. Shared Google Drive**

- Action: Yuchen Dong will set up the shared drive and send the link to all team members by 2:20 p.m.

**3. Requirement Elicitation Questions**

- Each person will collect and consolidate requirement elicitation questions, covering game positioning, target users, platform, registration, communication, save function, usability standards, gameplay, and details.
- Ensure all aspects of user requirements are covered and supplement as needed.

**4. Review Game Flow**

- The team will review the game flow to ensure everyone understands project progression and milestones.

---

### Team Meeting 3

**Date:** 08/08/2024  
**Time:** 16:15 – 17:15  
**Attendees:** All team members

**1. Create Do/Be/Feel List**

- Brainstormed different game mechanisms and group patterns: random, teacher-assigned, student self-selected.
- Explored time control, role features, and edited the Do/Be/Feel list (roles, features, quality, emotional goals).

**2. Individual Task Discussion**

- Discussed use cases and persona design adjustments.
- Clarified test cases, persona groups, task assignment, and progress tracking.

**3. Refine Do/Be/Feel List**

- Detailed player actions for the "Do" dimension.
- Decided QR scan is optional but included; roles assigned by mentor after entering.
- Confirmed requirements: voice/chat, actions, voting, dice roll.

**Task Assignment**

- Tongjia, Sixuan: Requirement consolidation  
- Yuxing, Yuchen, Xinyi, Wenyao, Jiayuan: Who/Do/Be/Feel  
- Wenquan, Runbing, Jiayuan: Persona

---

### Team Meeting 4

**Date:** 10/08/2024  
**Time:** 15:00 – 16:30  
**Attendees:** All team members

**1. Upload Task Progress on Slack**

- All members should regularly upload progress to Slack for team and supervisor review.

**2. Learn GitHub Pull Request Process**

- Everyone needs to use PR to avoid code conflicts.

**3. Persona Upload and Review**

- Runbing creates a persona branch; Jiayuan, Wenquan, Runbing each upload one persona (two students, one mentor).
- Others review and improve content and README with a description table (due next Thursday).

**4. Review Requirement Elicitation File**

- Team discusses and improves the requirements document; remove redundancy.

**5. Review Project Background**

- Wenyao will add rationality justification to the background.

**6. Assign User Story**

- Scrum Master assigns user story creation tasks, with first drafts due next Thursday.

---

### Team Meeting 5

**Date:** 12/09/2024  
**Time:** 17:15 – 20:15  
**Attendees:** All team members

**Agenda**

- Review last week’s progress
- Individual presentation

**Progress**

- ER diagram
- High-fidelity prototype
- Frontend and backend setup complete

**Discussion**

- Whether to keep login function (pros: reconnect/history; cons: extra complexity for educational setting)
- Client walkthrough of lo-fi prototype on the 13th; hi-fi prototype for style feedback

**Plan**

- Finish high-fidelity prototype next week
- Finalize frontend code standards
- Organize data samples

---

### Team Meeting 6

**Date:** 20/08/2024  
**Time:** 15:15 – 16:00  
**Attendees:** All team members

**Agenda**

- Review and edit who/do/be/feel document (25 min)
- Task division for user stories & motivation model (20 min)

**Discussion**

- Based on client feedback from 16/08, team refined the who/do/be/feel document.
- Detailed player actions and system support, including admin access, tutorial guidance, record-keeping, and analytics.
- Clarified responsibilities and broke down modules for acceptance criteria and MoSCoW marking.

**Client Questions**

- When to send emoji feedback and display methods
- Final election process and voting rules

**Tasks**

- Finish user stories and motivation model by Friday
- Start lo-fi prototype next week

---

### Team Meeting 7

**Date:** 22/08/2024  
**Time:** 16:15 – 17:15  
**Attendees:** All team members

**1. Review User Stories**

- Final review of user stories and motivational model.

**2. Assign Tasks for Next Steps**

- Tasks divided by competence criteria; each person is responsible for their part.
- **Mood Board:** Sixuan Chen, Wenyao Wang
- **Lo-Fi Prototype:** Xinyi Yuan, Wenquan Wan, Runbing Wang, Jiayuan Li
- **Technique Justification:** Yingyi Luan, Yuxing Huang, Tongjia Hu, Yuchen Dong

**Next Meeting:** 29/08/2024, 16:15 – 17:15

---

### Team Meeting 8

**Date:** 29/08/2024  
**Time:** 15:15 – 16:00  
**Attendees:** All team members

**Agenda**

- Frontend Framework Selection: React, Vue, Angular
- State Management: Redux
- Build Tools: Webpack, Vite
- CSS Selection: Native CSS
- Testing Tools: Jest
- Architecture Selection: Spring Framework
- Database Interface: MyBatis
- Testing Tools: JUnit, JMeter
- Deployment: Tomcat
- Database: PostgreSQL
- Version Control: GitHub
- Containerization: Docker
- CI/CD: GitHub, Jenkins
- Moodboard
- Lofi

**Frontend Framework Selection**

- React, Vue, and Angular were discussed; React chosen for familiarity and ecosystem.
- **UI Library:** Material-UI for components.

**State Management**

- Redux chosen as the state management solution for React.

**Build Tools**

- Webpack and Vite were discussed; decision pending.

**CSS Selection**

- Native CSS chosen for simplicity.

**Testing Tools**

- Jest selected for frontend component testing.

**Architecture Selection**

- Spring Framework chosen for backend.

**Database Interface**

- MyBatis chosen for database interaction.

**Testing Tools**

- JUnit for unit testing; JMeter for performance testing.

**Deployment**

- Tomcat selected as deployment server.

**Database**

- PostgreSQL chosen as the project database.

**Version Control**

- GitHub to be used for version control.

**Containerization**

- Docker selected for containerization.

**CI/CD**

- GitHub for CI/CD with Jenkins support.

**Moodboard**

- Dark theme, political landmarks, and border maps depict game events and conflicts.
- Cold colors used for political/war atmosphere; some elements highlight board game feel.

**Lofi**

- Four rounds; players select teams/participants.
- Fixed speaking time (configurable); chatbox (no voice); pros/cons interface for score.
- Discussed game flow and UI with two political parties for now.

---

### 📅 2025

### Team Meeting 9

**Date:** 23/03/2025  
**Time:** 15:00 – 17:00  
**Attendees:** All team members

**Agenda**

- Each member presents task progress, others provide feedback and make revisions

**Discussion**

- Action page: note whether the person making changes is the team leader
- Pros and cons: check if the editor is a user or tutor, display content accordingly
- Objective: decide controller for fetching history
- Other suggestions:
  - If frontend finds missing backend implementation, communicate immediately
  - Remove facilitator login; use room ID query instead
  - Students cannot use the name "facility"; only one per room
  - Frontend to add team chat room (immutable after creation, only add/delete allowed)
  - Action/arguments structure: ID field, locking, leader selection, only leader can edit (Slot0 default leader, flag icon)
  - Backend: user role determines access; only tutor can "End Round"
  - Show countdown warning before timeout
  - Change argument modification to delete button, per-group add/remove only
  - Backend should persist role info (sort joined list by timestamp)

- Update code and implement `sendMessage` in `useStompClient` (Wenquan)
  - Set input limits for pros/cons fields
  - Consider if argument needs dedicated slice
  - Clear RoundSlice at next round start
  - Add browser data persistence for frontend state (Yuchen)
  - Fix chat message persistence issues

**Task**

- Complete as many meeting-related development tasks as possible by Wednesday

---

### Team Meeting 10

**Date:** 27/03/2025  
**Time:** 17:00 – 19:00  
**Attendees:** All team members

**Agenda**

1. Code Progress Report
2. UI and Page Optimization
3. Lock Mechanism Optimization
4. Submission and Permission Process

**Discussion**

- **Code Progress:**
  - Wenyao: Code completed, lock mechanism added, but frontend needs baseline update.
  - Yuxing: Code completed,  nested Action button issues.
  - Tongjia: Locks added to some modules, but needs more debugging.
  - Yuchen: Role selection implemented, but has some bugs and state sync issues.
- **UI and Page Issues:**
  - Current style inconsistent, needs unified look.
  - Action module needs clear permissions: only leaders can add/delete; submitted actions can't be changed.
- **Lock Mechanism:**
  - Read-write locks and room-level locking discussed for concurrency and consistency.
  - Current lock implementation incomplete; further testing and optimization required.
- **Communication:**
  - Lack of communication caused delays; regular sync meetings recommended.

**Tasks**

1. **Frontend Update:** nickd – Update baseline and adjust modules.
2. **Lock Enhancement:** Wenyao Wang, Tongjia Hu – Improve lock implementation.
3. **UI Optimization:** Xinyi Yuan, Wenquan Wan, Yuxing Huang – Unify style, fix nested buttons, enforce permissions.
4. **Role Module Fix:** nickd – Fix bugs and state sync in role selection.
5. **Weekly Sync:** All members – Hold weekly sync meetings for timely progress.

---

### Team Meeting 11

**Date:** 16/04/2025  
**Time:** 17:00 – 19:00  
**Attendees:** All team members

**Agenda**

1. Code Progress Report
2. Frontend & Backend Integration
3. Final Voting & Timer

**Discussion**

- Each member reported on backend score calculation, unit test refactoring, emoji and voting sync, frontend-backend JSON issues
- Redis parsing, frontend data flow, and player data retrieval challenges
- Unit test progress slow; UI and interaction details need improvement
- CI and code quality process; task assignments

**Tasks**

- Wenyao Wang: Complete JUnit tests, delete deprecated cases
- Runbing: Maintain GitHub Wiki
- Tongjia Hu & Yuchen Dong: Implement countdown sync
- Yuxing Huang: Write API documentation
- Lolly: Set up CI/CD pipeline
- Xinyi Yuan: Organize meetings and unify UI design
- Wenquan Wan & Sixuan Liu: Refine final voting logic

---

### Team Meeting 12

**Date:** 02/05/2025  
**Time:** 21:00 – 22:00  
**Attendees:** All team members

**Agenda**

1. Code Progress (Timer & Voting)  
2. Poster  
3. Team Reflection Report

**Discussion**

- The poster requires a screenshot from the game; the border of the inserted image needs to be adjusted.  
- The subsequent stages of the game process (gameplay → voting → outcome) need to be connected for better flow.  
- The Team Reflection Report needs improvement:  
  - The first section should highlight improvements based on Leon’s feedback.  
  - Redundant content should be removed.  
- CI and code quality tasks were discussed and re-assigned.

**Tasks**

- **Wenyao Wang, Yuxing Huang & Wenquan Wan:** Improve the Team Reflection Report.  
- **Runbing:** Refine the poster layout and content.  
- **Tongjia Hu & Yuchen Dong:** Implement countdown synchronization.  
- **Xinyi Yuan:** Develop the game round function.  
- **Wenquan Wan, Sixuan Liu & Jiayuan Li:** Refine the final voting logic.


