# CareBridge: Hospital & Lab Network

**CareBridge** is a Java Swing desktop application that connects a **hospital** and **diagnostic labs** in one digital network.
Hospital admins register patients and assign them to doctors, doctors order lab tests from partner labs,
lab technicians run the tests and send the results back, and lab admins manage their staff and supplies.
All data is stored in a **MySQL** database that runs in **Docker** and is accessed through **JDBC**.

**Tech stack:** Java 17 · Java Swing (FlatLaf look and feel) · MySQL 8 in Docker · JDBC (MySQL Connector/J) · Maven · Git/GitHub

**Author:** Renu Khare

---

## Contents

1. [Problem statement](#1-problem-statement)
2. [Players and their contributions](#2-players-and-their-contributions)
3. [Enterprises, organizations and roles](#3-enterprises-organizations-and-roles)
4. [Work requests](#4-work-requests)
5. [Features by role](#5-features-by-role)
6. [System design](#6-system-design)
7. [Data model](#7-data-model)
8. [Implementation techniques](#8-implementation-techniques)
9. [Setup and run](#9-setup-and-run)
10. [Screenshots: application](#10-screenshots-application)
11. [Screenshots: database CRUD in MySQL Workbench](#11-screenshots-database-crud-in-mysql-workbench)
12. [Lab topics covered](#12-lab-topics-covered)
13. [GitHub workflow](#13-github-workflow)
14. [Requirement checklist](#14-requirement-checklist)
15. [Presentation outline](#15-presentation-outline)
16. [Future improvements](#16-future-improvements)

---

## 1. Problem statement

**What is the system used for?**
CareBridge is the communication platform between a hospital and the outside labs that run its diagnostic tests.

**Which issue does it solve?**
In many hospitals, test orders still travel between doctors and labs on paper, by phone or by fax.
Orders get lost, patients wait days for results, the same patient can be assigned twice, and nobody can see
where a request is stuck. Labs also have no structured way to ask for supplies when they run low.

**How well does it solve it?**
Every hand-off becomes a tracked **work request** with a sender, a receiver, a status and a timestamp
(`Pending → In Progress → Completed / Accepted / Rejected`).

- Doctors order tests in a few clicks and the results come back to the same doctor automatically.
- Each user sees only the work that belongs to their role, in their own queue.
- Admins see live numbers and charts on a dashboard.
- Every step is stored in MySQL, so nothing is lost and the full history can be checked at any time.

## 2. Players and their contributions

| Player | Contribution to the network |
|---|---|
| **City General Hospital** (enterprise) | Owns the patients and the medical decisions |
| Hospital Admin | Registers patients, manages doctor accounts, assigns patients to doctors |
| Doctor | Examines assigned patients, orders lab tests, reviews the results |
| **Precision Diagnostics Lab** and **Metro Pathology Lab** (enterprises) | Own the testing equipment and the specialists |
| Lab Admin | Manages technician accounts, approves supply requests, monitors the lab workload |
| Lab Technician | Picks tests from the shared queue, runs them, sends the results back to the doctor |

### Why each enterprise is essential

- **Without the hospital**, the lab has no patients and nobody to order tests or act on the results.
- **Without the lab**, the hospital cannot diagnose: it has no equipment to run blood, thyroid or other tests.
- **Only together** do they deliver the full value: a correct diagnosis based on fast, reliable, traceable test results.
  The two cross-enterprise work requests (Lab Test Request and Test Result Report) are exactly where this value is created.

## 3. Enterprises, organizations and roles

```
EcoSystem: CareBridge Health Network
├── Enterprise: City General Hospital (Hospital)
│   ├── Organization: Hospital Administration  → Role: Hospital Admin  (admin)
│   └── Organization: Medical Department       → Role: Doctor          (normal user)
├── Enterprise: Precision Diagnostics Lab (Lab)
│   ├── Organization: Lab Administration       → Role: Lab Admin       (admin)
│   └── Organization: Testing Department       → Role: Lab Technician  (normal user)
└── Enterprise: Metro Pathology Lab (Lab)
    ├── Organization: Lab Administration       → Role: Lab Admin       (admin)
    └── Organization: Testing Department       → Role: Lab Technician  (normal user)
```

That is **3 enterprises** (1 hospital + 2 labs) and **4 roles** (2 admin + 2 normal).

## 4. Work requests

| # | Work request | From → To | Scope |
|---|---|---|---|
| WR1 | **Patient Assignment** | Hospital Admin → Doctor | Inside the hospital |
| WR2 | **Lab Test Request** | Doctor (Hospital) → Lab Technician queue (Lab) | **Between enterprises** |
| WR3 | **Test Result Report** | Lab Technician (Lab) → Doctor (Hospital) | **Between enterprises** |
| WR4 | **Equipment Request** | Lab Technician → Lab Admin queue | Inside the lab |

### Hierarchy and status

- Every request has a **sender**, a **receiver** (a person, or a role queue inside an enterprise) and a **status**.
- Requests sent to a **queue** can be picked up by any user with that role. The first technician who clicks
  **Accept and start** claims the test; the update is conditional, so two technicians can never claim the same test.
- Status moves forward only: `PENDING → IN_PROGRESS → COMPLETED`, or `PENDING → ACCEPTED`, or `→ REJECTED` with a reason.
- Only **pending** requests can be cancelled by their sender.

### End-to-end flow (the live demo)

1. The **Hospital Admin** registers a patient and sends a **Patient Assignment** (WR1) to a doctor.
2. The **Doctor** accepts it. The patient appears under *My patients* (request and patient update run in one transaction).
3. The doctor chooses a partner lab and orders a test (**Lab Test Request**, WR2).
4. A **Lab Technician** at that lab accepts the test from the queue, runs it and enters the result.
5. The result goes back to the doctor (**Test Result Report**, WR3) and the lab test is closed, in one transaction.
6. The doctor reads the result and marks it as reviewed.
7. When supplies run low, the technician sends an **Equipment Request** (WR4), which the **Lab Admin** approves or rejects.

## 5. Features by role

| Role | What they can do |
|---|---|
| **Hospital Admin** | Dashboard (number cards + bar chart) · full CRUD on patients · full CRUD on doctor accounts · send and cancel patient assignments |
| **Doctor** | Accept or reject assigned patients · view own patients · order lab tests from any partner lab · cancel pending orders · read and review results |
| **Lab Admin** | Dashboard · approve or reject equipment requests · view every test the lab received · full CRUD on technician accounts |
| **Lab Technician** | Accept tests from the shared queue · enter results · reject tests with a reason · create and cancel equipment requests |

## 6. System design

### Architecture

```
ui (Swing screens)  →  model (business objects)  →  dao (JDBC CRUD)  →  MySQL 8 in Docker
```

```
src/main/java/com/carebridge
├── Main.java                 entry point (checks the database, opens the login window)
├── db/DBConnection           JDBC connection settings
├── dao/                      GenericDAO<T> interface + UserAccountDAO, PatientDAO, WorkRequestDAO, EnterpriseDAO
├── exception/                ValidationException, DataAccessException
├── model/
│   ├── EcoSystem             singleton at the top of the hierarchy
│   ├── enterprise/           Enterprise (abstract) → Hospital, Lab
│   ├── organization/         Organization (abstract) → AdministrationOrganization, DoctorOrganization, LabTestingOrganization
│   ├── role/                 Role (abstract) → HospitalAdminRole, DoctorRole, LabAdminRole, LabTechnicianRole
│   ├── workrequest/          WorkRequest (abstract) → PatientAssignmentRequest, LabTestRequest, TestResultReport, EquipmentRequest
│   └── UserAccount, Patient, enums (RoleType, RequestType, RequestStatus, EnterpriseType)
├── ui/
│   ├── LoginFrame, MainFrame
│   ├── common/               reusable components (WorkAreaPanel, RequestListPage, StaffManagementPanel, DashboardPanel, BarChartPanel)
│   └── hospitaladmin/  doctor/  labadmin/  labtech/
└── util/                     Validator, PasswordUtil
```

### OOP concepts used

| Concept | Where |
|---|---|
| **Abstraction** | `Enterprise`, `Organization`, `Role`, `WorkRequest`, `WorkAreaPanel`, `RequestListPage` are abstract classes |
| **Inheritance** | `Hospital` and `Lab` extend `Enterprise`; 4 role subclasses; 4 work request subclasses; pages extend `RequestListPage` |
| **Polymorphism** | `role.createWorkArea()` builds a different screen for each role; `getSummary()` and `describe()` differ per request type |
| **Interfaces** | `GenericDAO<T>` (CRUD contract with generics), `Refreshable`, `UIUtil.Action` (functional interface) |
| **Encapsulation** | private fields with getters and setters; all input checks in `Validator` |
| **Design patterns** | Singleton (`EcoSystem`), Factory methods (`Role.of`, `Enterprise.create`, `WorkRequest.newInstance`), DAO, MVC |
| **Exception handling** | custom checked exceptions; `UIUtil.safely(...)` wraps every button so the app never crashes |
| **Collections and generics** | `List`, `Map`, `LinkedHashMap`, `GenericDAO<T>` |

### Class diagram

Made with Visual Paradigm from the PlantUML source in [`docs/diagrams/CareBridge_ClassDiagram.puml`](docs/diagrams/CareBridge_ClassDiagram.puml).

![CareBridge class diagram](docs/diagrams/lab10-classdiagram.png)

### Use case diagram

Made with Visual Paradigm from the PlantUML source in [`docs/diagrams/CareBridge_UseCase.puml`](docs/diagrams/CareBridge_UseCase.puml).
The **red dashed arrows** are the two work requests that travel between the hospital and the lab.

![CareBridge use case diagram](docs/diagrams/lab10-usecase.png)

## 7. Data model

### ER overview

```mermaid
erDiagram
    ENTERPRISE ||--o{ USER_ACCOUNT : employs
    ENTERPRISE ||--o{ PATIENT : registers
    USER_ACCOUNT ||--o{ PATIENT : "treats (doctor)"
    USER_ACCOUNT ||--o{ WORK_REQUEST : sends
    USER_ACCOUNT ||--o{ WORK_REQUEST : receives
    ENTERPRISE ||--o{ WORK_REQUEST : "receiver enterprise"
    PATIENT ||--o{ WORK_REQUEST : about
    WORK_REQUEST ||--o| WORK_REQUEST : "result of"
```

### Tables

| Table | Key columns | Stores |
|---|---|---|
| `enterprise` | `id`, `name`, `type` (HOSPITAL / LAB), `address` | The hospital and the labs |
| `user_account` | `id`, `username` (unique), `password_hash`, `full_name`, `email`, `role`, `enterprise_id` → enterprise | Every login account |
| `patient` | `id`, `full_name`, `age`, `gender`, `phone`, `doctor_id` → user_account, `hospital_id` → enterprise | Patients registered at the hospital |
| `work_request` | `id`, `request_type`, `status`, `sender_id`, `receiver_id`, `receiver_enterprise_id`, `receiver_role`, `patient_id`, `parent_request_id`, `test_type`, `priority`, `item_name`, `quantity`, `message`, `result_text`, `created_at`, `resolved_at` | All 4 kinds of work requests |

`work_request` uses **single-table inheritance**: the `request_type` column decides which Java subclass is created
when a row is read. Foreign keys protect the data: a deleted patient also removes their requests (`ON DELETE CASCADE`),
and staff accounts that already sent work requests cannot be deleted.

Full script with sample data: [`db/schema.sql`](db/schema.sql).

## 8. Implementation techniques

- **Layered design (MVC):** screens never write SQL; they call DAO classes, which return model objects.
- **JDBC with `PreparedStatement`** everywhere, which protects against SQL injection.
- **Transactions (commit / rollback):** accepting a patient updates the request and the patient together;
  completing a test closes the lab test and creates the result report together.
- **Safe shared queue:** a test is claimed with a conditional update (`WHERE receiver_id IS NULL`), so two technicians
  cannot take the same test.
- **Password hashing:** passwords are stored as SHA-256 hashes, never as plain text.
- **Input validation:** names, ages, phone numbers, emails, usernames and passwords are checked before any SQL runs,
  and duplicate requests (for example, a second pending assignment for the same patient) are blocked.
- **No crashes:** every action runs through `UIUtil.safely(...)`, which turns any problem into a clear dialog.
  If the database is not running, the app explains how to start it instead of failing.
- **Data visualization:** dashboards with number cards and bar charts drawn with Java2D.

## 9. Setup and run

### Tools

- **JDK 17** or newer
- **Apache NetBeans** or **IntelliJ IDEA Community** (both open Maven projects directly)
- **Docker Desktop**
- **MySQL Workbench** (to view the data)
- **Git**

### Steps

```bash
# 1. Get the code
git clone https://github.com/renukhare-13/lab10-carebridge.git
cd lab10-carebridge

# 2. Start MySQL in Docker (creates the tables and sample data on the first run)
docker compose up -d

# 3. Run the app
#    NetBeans / IntelliJ: open the folder as a Maven project and run com.carebridge.Main
#    or from a terminal:
mvn compile exec:java
```

Wait about 30 seconds after `docker compose up -d` the first time, while MySQL initializes.

**Connect MySQL Workbench:** host `127.0.0.1`, port `3307`, user `carebridge`, password `carebridge123`, schema `carebridge_db`.
Port 3307 is used so it does not clash with a MySQL already installed on the computer.

**Reset the database to the sample data:**

```bash
docker compose down -v
docker compose up -d
```

### Demo accounts

| Username | Password | Role | Enterprise |
|---|---|---|---|
| `hadmin` | `admin123` | Hospital Admin | City General Hospital |
| `doctor1` | `doctor123` | Doctor | City General Hospital |
| `doctor2` | `doctor123` | Doctor | City General Hospital |
| `labadmin` | `admin123` | Lab Admin | Precision Diagnostics Lab |
| `labtech1` | `tech123` | Lab Technician | Precision Diagnostics Lab |
| `labtech2` | `tech123` | Lab Technician | Precision Diagnostics Lab |
| `labadmin2` | `admin123` | Lab Admin | Metro Pathology Lab |
| `labtech3` | `tech123` | Lab Technician | Metro Pathology Lab |

A test ordered from a lab appears only in **that lab's** technician queue. To demo **Delete** for accounts,
create a new account first and delete that one; accounts that already sent work requests are protected.

### Troubleshooting

| Problem | Fix |
|---|---|
| "Database not reachable" | Start Docker Desktop, run `docker compose up -d`, wait 30 seconds |
| Changes do not show | Click **Refresh** on the page, or right-click the project → Clean and Build |
| "WARNING: restricted method" lines in the console | Harmless notice from newer Java versions about FlatLaf |

## 10. Screenshots: application

| Screen | Screenshot |
|---|---|
| Login | ![Login](screenshots/app/01-login.png) |
| Hospital Admin: dashboard | ![Hospital dashboard](screenshots/app/02-hospital-dashboard.png) |
| Hospital Admin: patients (CRUD) | ![Patients](screenshots/app/03-patients.png) |
| Hospital Admin: assignment request sent (WR1) | ![Assign request](screenshots/app/04-assign-request.png) |
| Doctor: patient assignments | ![Doctor assignments](screenshots/app/05-doctor-assignments.png) |
| Hospital Admin: doctor accounts (CRUD) | ![Doctors](screenshots/app/06-doctors.png) |
| Doctor: order lab test (WR2) | ![Order lab test](screenshots/app/07-order-lab-test.png) |
| Lab Technician: test queue | ![Lab test queue](screenshots/app/08-lab-test-queue.png) |
| Lab Technician: equipment request (WR4) | ![Equipment request](screenshots/app/09-equipment-request.png) |
| Lab Admin: dashboard | ![Lab dashboard](screenshots/app/10-lab-dashboard.png) |
| Lab Admin: equipment approval | ![Equipment approval](screenshots/app/11-equipment-approval.png) |
| Lab Admin: all lab tests | ![All lab tests](screenshots/app/12-all-lab-test.png) |
| Doctor: lab results (WR3) | ![Lab results](screenshots/app/13-lab-results.png) |
| Input validation message | ![Validation](screenshots/app/14-validation.png) |
| Lab Admin: technician accounts (CRUD) | ![Technicians](screenshots/app/15-technicians.png) |

All files: [`screenshots/app/`](screenshots/app)

## 11. Screenshots: database CRUD in MySQL Workbench

Each action was done **in the app**, and the result was checked in MySQL Workbench.

### Patients (`SELECT * FROM patient;`)

| CRUD | Before | After |
|---|---|---|
| **Create** (register a patient) | ![](screenshots/db-crud/01-create-patient-before.png) | ![](screenshots/db-crud/02-create-patient-after.png) |
| **Update** (edit a patient) | ![](screenshots/db-crud/03-update-patient-before.png) | ![](screenshots/db-crud/04-update-patient-after.png) |
| **Delete** (delete a patient) | ![](screenshots/db-crud/06-delete-patients-before.png) | ![](screenshots/db-crud/08-delete-patients-after.png) |

**Read:** the app's patient table matches the database:
![Read patients](screenshots/db-crud/05-read-patients.png)

Delete confirmation in the app:
![Delete confirmation](screenshots/db-crud/07-delete-demo-patient-before.png)

### Doctor accounts (`SELECT id, username, full_name, email, role FROM user_account;`)

Database before the changes:
![Users before](screenshots/db-crud/09-create-user-before.png)

| CRUD | Action in the app | Database after |
|---|---|---|
| **Create** (add a doctor) | ![](screenshots/db-crud/10-create-doctor.png) | ![](screenshots/db-crud/11-create-doctor-after.png) |
| **Update** (edit a doctor) | ![](screenshots/db-crud/12-update-doctor-before.png) | ![](screenshots/db-crud/13-update-doctor-after.png) |
| **Delete** (delete a doctor) | ![](screenshots/db-crud/14-delete-doctor-before.png) | ![](screenshots/db-crud/15-delete-testdoctor-after.png) |

### Work requests stored in the database

All four work request types with their statuses (`SELECT ... FROM work_request ORDER BY id DESC;`):
![Work requests](screenshots/db-crud/16-work-request.png)

All files: [`screenshots/db-crud/`](screenshots/db-crud)

## 12. Lab topics covered

| Lab topic | Where it is used in CareBridge |
|---|---|
| Lab 1: Java IDE and setup | Maven project that opens in NetBeans or IntelliJ (`pom.xml`) |
| Lab 2 and 3: Java Swing | All screens: `JFrame`, `JPanel`, `JTable`, `JTabbedPane`, forms, dialogs, layouts |
| Lab 4: Navigation flow in Swing | Login → role-based main window → tabs → sign out back to login |
| Lab 5: MVC pattern | Model (`model`), View (`ui`), data access and controller logic (`dao` + event handlers) in separate packages |
| Lab 6: Docker | MySQL runs in Docker (`docker-compose.yml`) |
| Lab 7: JDBC with Swing | `DBConnection` + DAO classes using `PreparedStatement` and transactions |
| Lab 8: Data visualization | Hospital and lab dashboards with number cards and bar charts (`DashboardPanel`, `BarChartPanel`) |

## 13. GitHub workflow

The project was built feature by feature, with **multiple commits on multiple branches**, each merged into `develop`
through a Pull Request, and `develop` merged into `main` for the release.

| Branch | Feature |
|---|---|
| `main` | Stable release |
| `develop` | Integration branch |
| `feature/database-setup` | Docker, schema, sample data, JDBC connection |
| `fix/rename-database` | Database renamed to `carebridge_db` |
| `refactor/rename-to-carebridge` | App and Java package renamed to CareBridge |
| `feature/model-layer` | Enums, organizations, enterprises, users, patients, work requests |
| `feature/dao-layer` | Exceptions, validation, password hashing, all DAO classes |
| `feature/login-and-ui-base` | Shared UI, roles, login screen, main window |
| `feature/hospital-admin` | Staff CRUD, patient CRUD, patient assignments |
| `feature/doctor` | Accept patients, order lab tests, review results |
| `feature/lab-technician` | Test queue, equipment requests |
| `feature/lab-admin` | Equipment approvals, all lab tests |
| `feature/dashboards` | Bar chart and dashboard components |
| `docs/readme-and-screenshots` | README, diagrams, documentation, screenshots |

Guides: [`docs/GIT_WORKFLOW.md`](docs/GIT_WORKFLOW.md) · [`docs/PRESENTATION_OUTLINE.md`](docs/PRESENTATION_OUTLINE.md)

## 14. Requirement checklist

| Requirement | Where it is met |
|---|---|
| Running Java Swing application | `ui/` package, run `com.carebridge.Main` |
| At least 2 enterprises / organizations | 1 hospital + 2 labs, each with 2 organizations (section 3) |
| 4 roles (2 normal, 2 admin) | Hospital Admin, Lab Admin, Doctor, Lab Technician |
| At least 4 work requests, at least 2 between enterprises | WR1 to WR4; WR2 and WR3 are between enterprises (section 4) |
| Work requests with a reasonable hierarchy | Sender → receiver or role queue, with statuses (section 4) |
| Logical alignment with the real process | Admin assigns → doctor orders → lab tests → result returns (section 4) |
| Database CRUD (mandatory) | Patients, doctor and technician accounts (sections 5 and 11) |
| JDBC with the MySQL driver | `dao/` package, MySQL Connector/J |
| MySQL hosted in Docker | `docker-compose.yml` |
| OOP hierarchy (classes, interfaces) | Section 6 |
| Class diagram + use case diagram | Section 6 |
| Data visualization | Dashboards with number cards and bar charts |
| Bug-free, no crashes | Validation + `UIUtil.safely` + clear database messages (section 8) |
| Good UI / UX | Consistent theme, colored statuses, clear confirmations and messages |
| Lab topics covered | Section 12 |
| Screenshots of all screens in the repo | Section 10, `screenshots/app/` |
| Screenshots of CRUD in MySQL Workbench in the repo | Section 11, `screenshots/db-crud/` |
| Multiple commits on multiple branches | Section 13 |
| README with project information and setup | This file |

## 15. Presentation outline

Full version: [`docs/PRESENTATION_OUTLINE.md`](docs/PRESENTATION_OUTLINE.md).

| # | Slide | Content |
|---|---|---|
| 1 | Title | CareBridge: Hospital & Lab Network, presenter, course, date |
| 2 | Problem | Paper, phone and fax between doctors and labs: lost orders, slow results, no visibility |
| 3 | Solution | One platform where every hand-off is a tracked work request with a status |
| 4 | Players and their contributions | Hospital (patients, doctors, decisions) and labs (equipment, specialists, results); why neither can deliver the value alone |
| 5 | Roles | Hospital Admin and Lab Admin (admin), Doctor and Lab Technician (normal users) |
| 6 | Work requests | The 4 requests, with the 2 cross-enterprise ones highlighted |
| 7 | Use case diagram | Actors, use cases and the work request arrows (section 6) |
| 8 | Class diagram | Abstract classes, inheritance, polymorphism (`createWorkArea`), `GenericDAO<T>` (section 6) |
| 9 | Data model | The 4 tables and the ER diagram; `work_request` stores all request types (section 7) |
| 10 | Technology | Java Swing, MySQL 8 in Docker, JDBC, Maven, Git and GitHub |
| 11 | Implementation highlights | Transactions, safe shared queue, validation, no-crash error handling (section 8) |

## 16. Future improvements

- A patient portal where patients can see their own results.
- Email or in-app notifications when a request changes status.
- Export of lab results to PDF.
- Reports on average test turnaround time per lab.
