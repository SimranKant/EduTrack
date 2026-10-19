# 🚀 EduTrack — Academic Coursework & Submission Lifecycle Platform

[![Java Version](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.6-02569B?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![Database](https://img.shields.io/badge/SQLite-3.43-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![Build](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Architecture](https://img.shields.io/badge/Architecture-4--Tier_Enterprise-6366F1?style=for-the-badge)](https://github.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)](LICENSE)

> **An enterprise desktop platform for academic coursework publishing, digital file submissions, real-time policy-driven penalty evaluation, and audited grading management.**

---

## ⚡ Quick Start: How to Download & Run (60 Seconds)

If you are evaluating or exploring this project, follow these simple steps to run the application immediately:

### 📥 Step 1: Download the Repository

Choose **one** of the following:

#### Option A: Clone via Git (Recommended)
```bash
git clone https://github.com/your-username/edutrack-coursework-platform.git
cd edutrack-coursework-platform
```

#### Option B: Download as ZIP
1. Click the green **`Code`** button at the top right of this GitHub page.
2. Select **`Download ZIP`**.
3. Extract the downloaded ZIP archive to a folder of your choice.
4. Open the extracted folder in your terminal or file explorer.

---

### ☕ Step 2: Check Prerequisites

Ensure you have **Java 21 or higher** installed:
```bash
java -version
```
> If you don't have Java 21, download it for free from [Eclipse Temurin JDK 21](https://adoptium.net/temurin/releases/?version=21) or [Oracle OpenJDK 21](https://jdk.java.net/21/).

---

### 🚀 Step 3: Run the Application

Pick the method that best matches your operating system:

#### 🟢 Method 1: Windows 1-Click Runner (No Maven Required)
Double-click [`run.bat`](./run.bat) in the project root, or execute in Command Prompt / PowerShell:
```cmd
.\run.bat
```
> **How it works:** The launcher automatically references the bundled JavaFX and SQLite dependencies, builds if necessary, and starts the desktop UI immediately.

#### 🟠 Method 2: Cross-Platform via Maven (Windows / macOS / Linux)
```bash
mvn clean javafx:run
```

#### 🔵 Method 3: In Visual Studio Code
1. Open the project root folder in **VS Code**.
2. Install the **Extension Pack for Java** (by Microsoft).
3. Press **`F5`** (or go to **Run → Start Debugging**) and select **"Run Tracker (JavaFX)"**.

---

### 🔑 Step 4: Log In and Explore

Use any of the pre-configured accounts to experience the role-based workflows:

> **Universal Password for all accounts:** `pass123`

| Role | Username | Password | Operational Scope |
|:---|:---:|:---:|:---|
| 👑 **Administrator** | `admin` | `pass123` | Institutional registry, faculty appointments, student enrollments |
| 👨‍🏫 **Faculty (CS)** | `alice` | `pass123` | Prof. Alice Johnson (CS101, CS102) — Coursework publishing & analytics |
| 👨‍🏫 **Faculty (Math)** | `bob` | `pass123` | Prof. Bob Williams (MA101, MA102) — Grading & policy override management |
| 👤 **Student 1** | `carol` | `pass123` | Carol Davis (`CS2026-001`) — Active submissions & dynamic penalty feedback |
| 👤 **Student 2** | `dave` | `pass123` | Dave Evans (`CS2026-002`) — Grace period & overdue testing scenarios |

---

### ❓ Troubleshooting FAQ

<details>
<summary><b>1. "java is not recognized as an internal or external command"</b></summary>
Your Java JDK is not added to your system PATH environment variable. Install <a href="https://adoptium.net/temurin/releases/?version=21">JDK 21</a> and ensure the "Add to PATH" checkbox is enabled during installation.
</details>

<details>
<summary><b>2. "JavaFX runtime components are missing"</b></summary>
Run the application using <code>.\run.bat</code>, <code>mvn clean javafx:run</code>, or select the <b>"Run Tracker (JavaFX)"</b> launch configuration in VS Code. It uses <code>Launcher.java</code> which wraps JavaFX runtime initialization safely.
</details>

<details>
<summary><b>3. "database is locked" (SQLite busy error)</b></summary>
The system uses SQLite Write-Ahead Logging (<code>PRAGMA journal_mode = WAL;</code>) with a 5000ms busy timeout. If locked by a previous hanging process, ensure no orphan <code>java.exe</code> processes remain in Windows Task Manager.
</details>

---

## 📋 Table of Contents
- [Project Overview](#-project-overview)
- [Key Features](#-key-features)
- [System Architecture & UML Diagram](#-system-architecture--uml-diagram)
- [Submission Policy & Penalty Engine](#-submission-policy--penalty-engine)
- [End-to-End User Workflows](#-end-to-end-user-workflows)
- [Database Schema & ER Model](#-database-schema--er-model)
- [Design Patterns & OOP Principles](#-design-patterns--oop-principles)
- [Verification Test Scenarios](#-verification-test-scenarios)
- [Directory Structure](#-directory-structure)

---

## 📌 Project Overview

**EduTrack** is an academic management software engineered using **pure Java 21** and **JavaFX** with a high-concurrency SQLite backend. It provides automated coursework lifecycle tracking, from initial assignment publishing by faculty to submission, evaluation, and grading.

Modern educational institutions require fair, transparent, and policy-driven grading that accommodates real-world student needs. EduTrack solves this by embedding a **dynamic policy engine** that enforces grace windows, graduated late penalties, minimum score floors, and audited faculty override workflows with transactional integrity.

The system is built completely without FXML or XML layouts, utilizing a 100% programmatic JavaFX architecture that delivers responsive UI performance and compile-time type safety.

---

## ✨ Key Features

- **🔐 Role-Based Access Control (RBAC):** Distinct dashboards and security boundaries for **Administrators**, **Faculty**, and **Students** secured with SHA-256 hashed credentials.
- **📚 Multi-Subject Academic Catalog:** Organize coursework by departmental offerings (`CS101`, `CS102`, `MA101`, `MA102`) with granular student enrollments.
- **⚖️ Policy-Driven Penalty Engine:** Mathematical rule evaluation calculating grace periods, partial-day rounding, penalty caps, and minimum grade protection floors.
- **📝 Audited Faculty Override Engine:** Faculty can grant an administrative penalty waiver per submission with mandatory justification, recorded in an immutable audit trail and enforced by database constraints.
- **💾 Dual Persistence Architecture:** Uploaded coursework stored in dedicated file storage (`storage/uploads/`) coupled with binary serialized Java objects (`.ser`) in `storage/archive/` using `ObjectOutputStream`.
- **⏱️ Background Daemon Multithreading:** An autonomous background thread (`DeadlineMonitorThread`) polls deadlines every 60 seconds as a JVM daemon without degrading JavaFX UI responsiveness.
- **📊 Real-Time Stream Analytics:** Parallel Java Stream pipelines aggregate submission records to compute live class averages, submission distributions, and dynamic JavaFX BarCharts.
- **🛡️ High-Concurrency Database Design:** Configured with SQLite Write-Ahead Logging (`PRAGMA journal_mode = WAL;`) and `PRAGMA busy_timeout = 5000;` for lock-free multi-threaded operations.

---

## 🏛️ System Architecture & UML Diagram

The project is structured according to a **4-Tier Enterprise Architecture**:
```
┌─────────────────────────────────────────────────────────────────┐
│                  1. JavaFX Presentation Layer                   │
│   LoginView  │  StudentDashboardView  │  FacultyDashboardView   │
│   AdminDashboardView  │  AssignmentFormView  │  GradeReportView │
└────────────────────────────────┬────────────────────────────────┘
                                 │ Event Listeners & Observables
┌────────────────────────────────▼────────────────────────────────┐
│                    2. Business Service Layer                    │
│   AssignmentService  │  SubmissionService                       │
│   LatePenaltyCalculator (Strategy Pattern Implementation)        │
└────────────────────────────────┬────────────────────────────────┘
                                 │ Business Domain Objects
┌────────────────────────────────▼────────────────────────────────┐
│                   3. Data Access Layer (DAO)                    │
│   StudentDao   │  FacultyDao   │  SubjectDao                    │
│   AssignmentDao   │   SubmissionDao   │   OverrideDao           │
└────────────────────────────────┬────────────────────────────────┘
                                 │ JDBC & PreparedStatements
┌────────────────────────────────▼────────────────────────────────┐
│                   4. Persistence & Storage Layer                │
│   SQLite Database (tracker.db - WAL Mode)                       │
│   File System (storage/uploads/ & storage/archive/*.ser)        │
└─────────────────────────────────────────────────────────────────┘
```

### UML Class Diagram
The complete system class diagram encompasses domain models, inheritance hierarchies, strategy interfaces, DAOs, threads, and UI views:

![System UML Class Diagram](./FINAL_SYSTEM_UML_DIAGRAM.png)

---

## ⚖️ Submission Policy & Penalty Engine

EduTrack features a configurable mathematical policy engine governing student submissions:

### Mathematical Specification

$$\text{Days Late} = \lceil \text{Seconds Overdue} \div 86400 \rceil$$

$$\text{Penalty Rate} = \min\Big(\text{Days Late} \times 3.0\%,\ 60.0\%\Big)$$

$$\text{Final Marks} = \max\Big(\text{Raw Marks} \times (1 - \text{Penalty Rate}),\ \text{Total Weight} \times 20\%\Big)$$

### Policy Rules Matrix

| Policy Rule | Configured Value | Specification & Enforcement |
|:---:|:---|:---:|:---|
| **Grace Window** | **3 Hours** | Submissions within 3 hours past deadline receive **0.0% penalty** (`ON_TIME`). |
| **Graduated Daily Rate** | **3.0% / Day** | Linear daily rate applied to assignment weight; partial days are rounded up. |
| **Penalty Cap** | **60.0%** | Cumulative penalty cannot exceed 60.0% of total assignment weight. |
| **Cutoff Threshold** | **7 Days (168 Hours)** | Submissions delayed past 7 days throw `LateSubmissionException` and are marked `REJECTED` (0.0 marks). |
| **Score Floor Protection** | **20.0%** | Accepted late submissions are guaranteed at least 20.0% of maximum marks. |
| **Administrative Override** | **1 Time Max** | Faculty can waive penalty with mandatory justification; enforced by SQLite `UNIQUE(submission_id)`. |

---

## 🖥️ End-to-End User Workflows

```mermaid
flowchart TD
    S(["Application Startup"]) --> L["Authentication Screen"]
    
    L -->|"Role: ADMIN"| A["Admin Control Center"]
    L -->|"Role: FACULTY"| F["Faculty Management Console"]
    L -->|"Role: STUDENT"| ST["Student Portal"]

    A --> A1["User Provisioning"]
    A --> A2["Faculty Management"]
    A --> A3["Course Enrollments"]
    
    F --> F1["Publish Coursework"]
    F --> F2["Inspect Live Analytics"]
    F --> F3["Grant Audited Override"]

    ST --> ST1["Track Enrolled Courses"]
    ST --> ST2["Upload Digital Submission"]
    ST2 --> ST3{"Policy Engine Evaluation"}
    
    ST3 -->|"Within Grace Window"| ST4["ON_TIME (0% Penalty)"]
    ST3 -->|"Within 7 Days"| ST5["LATE (Graduated + 20% Floor)"]
    ST3 -->|"Past 7 Days"| ST6["REJECTED (0 Marks)"]
    
    ST4 --> ST7["Commit DB Record + Serialized Archive"]
    ST5 --> ST7
    ST6 --> ST7

    style S fill:#38bdf8,stroke:#0369a1,color:#000000,stroke-width:2px
    style L fill:#fde047,stroke:#a16207,color:#000000,stroke-width:2px
    style A fill:#c084fc,stroke:#7e22ce,color:#000000,stroke-width:2px
    style F fill:#818cf8,stroke:#4338ca,color:#000000,stroke-width:2px
    style ST fill:#4ade80,stroke:#15803d,color:#000000,stroke-width:2px
    style ST3 fill:#fde047,stroke:#a16207,color:#000000,stroke-width:2px
    style ST4 fill:#4ade80,stroke:#15803d,color:#000000,stroke-width:2px
    style ST5 fill:#fb923c,stroke:#c2410c,color:#000000,stroke-width:2px
    style ST6 fill:#f87171,stroke:#b91c1c,color:#000000,stroke-width:2px
    style ST7 fill:#38bdf8,stroke:#0369a1,color:#000000,stroke-width:2px
```

### 1. Administrator Workflow
- **User Provisioning:** Onboard faculty and student profiles with SHA-256 password hashing.
- **Academic Enrollment Management:** Link students to specific academic courses (`CS101`, `MA101`, etc.) to partition assignment visibility.

### 2. Faculty Workflow
- **Coursework Authoring:** Define title, detailed guidelines, category (`QUIZ`, `MAJOR`), weight, and exact deadline.
- **Real-Time Grade Analytics:** View instant class performance statistics and distribution charts powered by Java Stream pipelines.
- **Administrative Override:** Review late submissions and apply an audited penalty waiver with formal justification.

### 3. Student Workflow
- **Academic Dashboard:** View personalized coursework list with live deadlines and submission statuses.
- **Digital File Submission:** Upload coursework files (`.pdf`, `.zip`, `.java`, `.txt`, `.docx`).
- **Real-Time Policy Preview:** Instant evaluation feedback displaying grace status, applied deductions, and final marks before submission.

---

## 🗄️ Database Schema & ER Model

The relational database is managed in SQLite with foreign keys enforced (`PRAGMA foreign_keys = ON;`).

```mermaid
erDiagram
    USERS {
        int id PK
        string username UK
        string password_hash
        string role
        int person_id
    }
    STUDENTS {
        int id PK
        string name
        string email UK
        string roll_number UK
    }
    FACULTY {
        int id PK
        string name
        string email UK
        string department
    }
    SUBJECTS {
        int id PK
        string code UK
        string name
        int faculty_id FK
    }
    ASSIGNMENTS {
        int id PK
        int faculty_id FK
        int subject_id FK
        string title
        string description
        string deadline
        real weight
        string category
    }
    SUBMISSIONS {
        int id PK
        int student_id FK
        int assignment_id FK
        string submitted_at
        string status
        string file_path
        real penalty_applied
        real final_marks
        int override_applied
    }
    PENALTY_OVERRIDES {
        int id PK
        int submission_id FK, UK
        int faculty_id FK
        string reason
        string overridden_at
    }

    STUDENTS ||--o{ SUBMISSIONS : submits
    ASSIGNMENTS ||--o{ SUBMISSIONS : contains
    FACULTY ||--o{ ASSIGNMENTS : creates
    FACULTY ||--o{ SUBJECTS : teaches
    SUBJECTS ||--o{ ASSIGNMENTS : categorizes
    SUBMISSIONS ||--o| PENALTY_OVERRIDES : audited_by
```

---

## 🧩 Design Patterns & OOP Principles

| Design Pattern / Principle | Implementation in Codebase |
|:---|:---|
| **Inheritance & Polymorphism** | Abstract base class `Person` extended by `Student` and `Faculty`, overriding `getRole()`. |
| **Strategy Pattern** | `PenaltyCalculator` interface implemented by `LatePenaltyCalculator` to encapsulate policy rules. |
| **Data Access Object (DAO)** | All database operations encapsulated in `StudentDao`, `FacultyDao`, `AssignmentDao`, `SubmissionDao`, etc. |
| **Singleton Pattern** | `DBConnection` manages SQLite connection lifecycles and thread-safe database initialization. |
| **Object Serialization** | `Submission` implements `Serializable` (`serialVersionUID = 1L`) archived into binary `.ser` files via `FileArchiver`. |
| **Multithreading & Daemon** | `DeadlineMonitorThread` extends `Thread` and runs with `setDaemon(true)` for non-blocking periodic monitoring. |
| **Functional Programming** | Generics, lambda expressions, and Java Stream pipelines used across analytics and filtering. |

---

## 🧪 Verification Test Scenarios

| # | Test Scenario | Inputs (Deadline vs. Submission) | Expected Status | Penalty | Floor Applied | Final Marks |
|:---:|:---|:---|:---:|:---:|:---:|:---:|
| **1** | On-Time Submission | Submitted 2h before deadline | `ON_TIME` | 0.0% | No | Full marks |
| **2** | Within Grace Period | Submitted 2h 30m after deadline | `ON_TIME` | 0.0% | No | Full marks |
| **3** | 1 Day Overdue | Submitted 16h after deadline | `LATE` | 3.0% | No | $97.0\% \times \text{weight}$ |
| **4** | Multi-Day Overdue | Submitted 48h after deadline (2 days) | `LATE` | 6.0% | No | $94.0\% \times \text{weight}$ |
| **5** | Maximum Penalty Cap | Submitted 21 days late (simulated) | `LATE` | 60.0% (Capped) | No | $40.0\% \times \text{weight}$ |
| **6** | Minimum Floor Protection | Raw mark 10/100, 18% penalty | `LATE` | 18.0% | **Yes (Floor 20%)** | 20.0 pts |
| **7** | Hard Cutoff Exceeded | Submitted $> 7$ days overdue | `REJECTED` | 100.0% | No | 0.0 pts |
| **8** | Faculty Override | Valid medical waiver applied | `OVERRIDDEN` | 0.0% (Waived) | No | Restored to 100% |
| **9** | Duplicate Override | Second waiver attempt on same submission | Error Alert | — | — | Blocked by DB |

---

## 📁 Directory Structure

```text
edutrack/
├── .vscode/                          # IDE launch and workspace configuration
├── db/
│   ├── schema.sql                    # 9-table SQLite DDL schema with constraints
│   └── tracker.db                    # Active SQLite database (WAL enabled)
├── storage/
│   ├── uploads/                      # Physical student submissions (.pdf, .zip, etc.)
│   └── archive/                      # Binary serialized .ser audit backups
├── src/
│   ├── Launcher.java                 # Standard main proxy launcher
│   ├── Main.java                     # JavaFX Application entry & daemon controller
│   ├── model/                        # Domain entities (Person, Student, Faculty, Assignment, etc.)
│   ├── service/                      # Business services & LatePenaltyCalculator
│   ├── dao/                          # JDBC DAOs (AssignmentDao, SubmissionDao, OverrideDao, etc.)
│   ├── threads/                      # DeadlineMonitorThread (daemon) & PenaltyBatchThread
│   ├── ui/                           # Programmatic JavaFX views (Dashboards, Upload, Reports)
│   ├── util/                         # DBConnection (WAL mode) & FileArchiver (Object Serialization)
│   └── exceptions/                   # Custom DatabaseException, LateSubmissionException, etc.
├── target/                           # Compiled .class binary files
├── FINAL_SYSTEM_UML_DIAGRAM.png      # Complete system UML architecture diagram
├── pom.xml                           # Maven project dependencies and build configuration
├── run.bat                           # 1-click execution batch script
└── README.md                         # Complete project documentation & guide
```

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE).
