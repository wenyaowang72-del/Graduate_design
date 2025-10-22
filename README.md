# Dutch-Election-Game-Simulation

## Project Background

The "Terror in Tilberg" project is being developed into software to enhance the educational experience in a tutorial setting, particularly addressing the challenges of engaging both in-person and online students. Originally designed as a Matrix Game by Tim Price, the game explores the political and security dynamics in the Netherlands during the lead-up to the 2017 general elections. It involves multiple roles, from terrorist organizations to political figures, each influencing the outcome through strategic decisions over six rounds.

The primary objective of developing this software is to facilitate inclusive participation for all students, regardless of their location. By digitizing the game, the client aims to ensure that online students can actively engage in the gameplay alongside their in-person peers, fostering a cohesive and interactive learning environment.

Additionally, the software will streamline the gameplay process, making it more efficient and manageable within the constraints of a tutorial session. 

## 🛠 User Manual

[Check out the user manual](https://www.canva.com/design/DAGonRKl_E8/lAAzB4tU07QgyptHbZsfLw/edit?utm_content=DAGonRKl_E8&utm_campaign=designshare&utm_medium=link2&utm_source=sharebutton)

## 🛠 Deployment Instructions
You can run the project in one of the following three ways, depending on your needs:

### 🚀 Option 1. Deployed on Render (Live Demo)
**Best for:**  
- Demonstrations or presentations  
- Quick access without setup  
- Non-technical stakeholders or testers
  
The project is live on Render. You can access the application via the following link:
https://swen90017-2024-deg.onrender.com

### 🐳 Option 2. Run with Docker
**Best for:**  
- Consistent environment across different machines  
- Avoiding manual installation of dependencies  
- Deploying to servers or running on CI/CD pipelines

1. To run the project using Docker, make sure you have [Docker](https://www.docker.com/) installed.  
👉 If you don’t have Docker yet, download and install **Docker Desktop** from the link above.  
After installation, make sure Docker is running (open Docker Desktop).

2. 🧰 Steps

  -  Open a terminal and navigate to the `app/` folder of this project:
     ```bash
     cd path/to/this-project/app
     ```
  - Make the `start.sh` script executable (only for the first time):
    ```bash
    chmod +x start.sh
    ```
  - Start the project with:
    ```bash
    ./start.sh
    ```
  - You can access the application via the following link: http://localhost:3000/

### 💻 Option 3. Run Locally
**Best for:**
- Developers working on the codebase
- Debugging and testing with full flexibility
- Customizing configuration for frontend/backend independently

#### ✅ Prerequisites

To run the project locally, ensure the following tools are installed:

- [Node.js (v18+)](https://nodejs.org/)
- [npm](https://www.npmjs.com/) or [pnpm](https://pnpm.io/) – for the frontend
- [Java 17+](https://adoptium.net/) – for the backend
- [Maven](https://maven.apache.org/) – optional if you use the included Maven wrapper (`mvnw`)


### 🧩 Backend (Spring Boot)

#### ☕ Redis (macOS via Homebrew)

Ensure [Homebrew](https://brew.sh/) is installed:

```bash
brew -v
```

If not:

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

Install Redis:

```bash
brew install redis
```

Start Redis:

```bash
brew services start redis
```

Test Redis:

```bash
redis-cli
ping
```

Expected output:

```
PONG
```

#### 🚀 Backend with Maven Wrapper

1. Navigate to backend folder:

```bash
cd path/to/this-project/app/backend
```

2. Make wrapper executable:

```bash
chmod +x mvnw
```

3. Run the backend:

```bash
./mvnw spring-boot:run
```

#### 🔧 Maven Wrapper Quick Reference

| Command                  | Description                       |
| ------------------------ | --------------------------------- |
| `./mvnw clean`           | Clean previous build artifacts    |
| `./mvnw install`         | Build and install into local repo |
| `./mvnw package`         | Create `.jar` file in `target/`   |
| `./mvnw spring-boot:run` | Run Spring Boot application       |

> Windows users: use `mvnw.cmd`

### 🧩 Frontend (React + Vite)

```bash
cd path/to/this-project/app/frontend
npm install
npm run dev
```

App runs on [http://localhost:5173](http://localhost:5173)


## Client

| Name       | Role   | Email                   |
| ---------- | ------ | ----------------------- |
| Bec Devitt | client | rebeccadevitt@gmail.com |

## Team Members

| Name         | Email                              | Profile                                                                                                                                         | Position           | Role Description                                                                                                                                                                                                                           |
|--------------|------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Wenyao Wang  | WENYAOW1@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Wenyao_Wang_profile.jpg" alt="Wenyao Wang" width="100"> | Product Owner      | Defines project vision, prioritizes tasks, communicates with Client(Bec), and ensures the team delivers value to the client.                                                                       |
| Xinyi Yuan   | yuaxy3@student.unimelb.edu.au      | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Xinyi_Yuan.jpg"  alt="Xinyi Yuan" width="100">          | Scrum Master       | Facilitates Scrum process, organizes sprint activities, removes team obstacles, and ensures efficient collaboration and sprint execution.                                                          |
| Runbing Wang | runbing@student.unimelb.edu.au     | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Runbing_Wang.jpg"  alt="Runbing Wang" width="100">      | Design Lead        | Oversees the overall design of the game simulation, ensuring visually engaging and user-friendly experiences for both online and in-person students.                                                |
| Yuxing Huang | yuxinhuang1@student.unimelb.edu.au | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Yuxing_Huang.jpg"  alt="Yuxing Huang" width="100">      | Quality Assurance  | Designs and implements test plans, performs testing, and ensures the software meets quality standards by identifying and fixing defects before release.                                             |
| Sixuan Chen  | sixchen1@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Sixuan_Chen.JPG" alt="Sixuan Chen" width="100">         | Quality Assurance  | Works alongside Yuxing to validate the product, performing manual and automated testing to guarantee high quality and performance.                                                                  |
| Tongjia Hu   | tongjiah@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Tongjia_Hu.jpg" alt="Tongjia Hu" width="100">           | Architecture Lead  | Designs the system’s architecture, selects technologies, and ensures scalability and efficiency of the project structure while coordinating with the development team.                               |
| Yingyi Luan  | luanyl@student.unimelb.edu.au      | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Yingyi_Luan.JPG"  alt="Yingyi Luan" width="100">        | Development Lead   | Oversees code implementation, manages development tasks, and ensures code quality and alignment with the project architecture.                                                                      |
| Yuchen Dong  | yuchdong@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Yuchen_Dong.jpg"  alt="Yuchen Dong" width="100">        | UX Design Lead     | Focuses on creating intuitive and accessible user interfaces, ensuring positive user experiences for both students and tutors.                                                                      |
| Wenquan Wan  | wenquanw@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Wenquan_Wan.JPG" alt="Wenquan Wan" width="100">         | UI Design Lead     | Designs the aesthetic elements of the user interface, such as layout, color schemes, and typography, working to integrate visual consistency across the project.                                     |
| Jiayuan Li   | jiayuan5@student.unimelb.edu.au    | <img src="https://github.com/lollyluan/Dutch-Election-Game-Simulation/blob/main/profile/Jiayua _Li.jpg" alt="Jiayuan_Li" width="100">           | Testing Lead       | Coordinates testing activities, ensures code is thoroughly tested, and resolves any bugs or issues before final deployment.                                                                         |










