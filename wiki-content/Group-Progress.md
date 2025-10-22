# Group Progress for DEG

This page documents the progress of the team throughout the project. Below you will find a summary of major milestones, progress reports, and relevant visual updates.

---

## 1. Introduction

The _"Terror in Tilberg"_ project is being developed to enhance the educational experience in a tutorial setting. The goal is to address the challenges of engaging both in-person and online students. Originally designed as a Matrix Game by Tim Price, the game explores the political and security dynamics in the Netherlands during the lead-up to the 2017 general elections. It involves multiple roles, from terrorist organizations to political figures, each influencing the outcome through strategic decisions over six rounds.

The primary objective of developing this software is to facilitate inclusive participation for all students, regardless of their location. By digitizing the game, the client aims to ensure that online students can actively engage in the gameplay alongside their in-person peers, fostering a cohesive and interactive learning environment.

Now that the project is halfway through, this submission will showcase our progress across the first four sprints, including:

- Deliverables by the End of the Project & Current Progress
- Latest Sprint Review
- Team Collaboration & Project Management Summary

---

## 2. Deliverables by the End of the Project & Current Progress

By the end of the semester, we aim to deliver:  
✅ Completed tasks  
🚗 In progress (with estimated completion date)  
(Tasks without marks have not started yet.)

### 2.1 **Fully Functional Digital Version of _Terror in Tilberg_ (Deployed Online)**

#### System Features
- **Data Persistence** ✅
  - Backend persistence + caching (Redis) ✅
  - Frontend persistence (Redux Persist) ✅
- **State Synchronization (WebSocket/HTTP)** ✅
- **Reconnection Support** 🚗 _ETA: 16/4_

#### Facilitator Features
- Create a room and generate a link/room code ✅
- Configure game settings ✅
- Control and display the game state 🚗 _ETA: 9/4_
- Basic game interface ✅
- Additional features:
  - Assign smile/sad faces to players 🚗 _ETA: 9/4_
  - Mark arguments as valid or not 🚗 _ETA: 9/4_

#### User Features
- Join a room using the facilitator's shared link ✅
- Select a role (each role can have up to 3 players, with one as the team leader) ✅
- Choose objectives for the role and discuss with teammates via in-game chat ✅
- Enter the main game interface and perform the following actions:
  - Chat with all players, teammates, or other teams ✅
  - Team leaders can add actions during their turn, visible to others 🚗 _ETA: 9/4_
  - Players can add and delete arguments (pros/cons) to actions ✅
  - View current scores (smile/sad faces) 🚗 _ETA: 9/4_
  - Access action history, including score records

#### Final Voting Stage
- Players vote for one of the two parties, with facilitator’s smile/sad faces influencing votes 🚗 _ETA: 16/4_
- A party wins immediately if it secures 10 votes 🚗 _ETA: 16/4_
- If no party reaches 10 votes, coalition-building begins 🚗 _ETA: 16/4_
  - The party with more votes tries to form a coalition first
  - If successful, they win; otherwise, the second party gets a chance

### 2.2 Testing and Quality Assurance
- Usability testing 🚗 _Ongoing_
- Unit testing 🚗 _Ongoing_

### 2.3 Documentation
- User instructions for users and facilitators
- Technical documentation for future development

### 2.4 Project Presentation & Handover
- Final demonstration to the client
- Deployment guide and maintenance instructions

---

## 3. Latest Sprint Review

The images below show the Gantt chart and progress for user stories completed in Sprint 4.

![Progress Image 1](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/images/group-progress/73591743930291_.pic.jpg)
![Progress Image 2](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/images/group-progress/73621743931266_.pic.jpg)
![Progress Image 3](https://github.com/feit-SWEN90017/SWEN90017-2024-DEG/blob/main/images/group-progress/73611743931205_.pic.jpg)


We completed all the planned user stories. In addition to the scheduled functionalities, we also carried out a comprehensive UI refactor and laid the groundwork for implementing the disconnection-reconnection feature in the next phase.

Initially, the reconnection functionality was categorised as a "could-have" feature. However, after further discussion and considering its importance to the user experience, we upgraded it to a "must-have" item. Although the user story for reconnection was not fully implemented in this sprint, both the frontend and backend teams made significant foundational progress in supporting it. Additionally, we performed a complete UI refactor in response to the mentor’s feedback on the UI.

Despite the increased scope, we completed all tasks, though not without challenges along the way. Furthermore, we conducted integration testing across both frontend and backend components. Every team member worked diligently and fulfilled their responsibilities throughout the sprint.

---

## 4. Team Collaboration & Project Management Summary

### What’s Going Well

- User stories are well-defined, and the project work is clearly divided among team members.
- The team atmosphere is harmonious, with smooth communication with the client.
- Timely code and peer reviews ensure high-quality work.

### Challenges & Solutions

1. **Challenge:** The project is split between frontend and backend development, requiring significant time to integrate both parts.  
   **Solution:** We organize joint development sessions where frontend and backend teams work together in smaller groups, focusing on specific features. Backend provides detailed API documentation for smoother integration.

2. **Challenge:** The game’s linear structure and complex functionality mean that the implementation of one feature may impact the integration and testing of the next feature.  
   **Solution:** For upcoming features, we will develop and test using mock data to avoid blocking progress.

3. **Challenge:** Both frontend and backend teams are using new frameworks, leading to a steep learning curve for some team members.  
   **Solution:** We provide internal technical support to help team members get up to speed with the frameworks. Additionally, we prepare backup plans for key functionalities in case the initial team members are unable to complete tasks in time.

---

> For ongoing updates, please check back regularly as this page will be updated with new milestones and reports.
