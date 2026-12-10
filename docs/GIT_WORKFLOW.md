# GitHub workflow for CareBridge

Your grade depends on your GitHub history. Graders want to see **many commits, on several branches, that show
each feature being built**. One big "upload project" commit is not accepted.

## Golden rules

1. **Never commit everything at once.** Add files feature by feature, in the order below.
2. **One feature = one branch.** Create the branch, commit 2-4 times, then merge it.
3. **Write clear commit messages** that say what changed: `Add PatientDAO with CRUD methods`, not `update`.
4. **Spread the work over several days.** Commit timestamps are visible, and 40 commits in 10 minutes looks fake.
5. **Push after every commit** so GitHub always has your latest work.
6. **Understand each file before you commit it.** You will have to explain the code in the live demo.

## One-time setup

```bash
git config --global user.name "Your Name"
git config --global user.email "your-github-email@example.com"
```

1. On GitHub, click **New repository**, name it `carebridge` (or your course naming), leave it empty, and create it.
2. In the project folder:

```bash
git init
git branch -M main
git remote add origin https://github.com/<your-username>/carebridge.git
```

## Branch structure

```
main        stable code that works (merge here at milestones)
 └── develop    integration branch (every feature branch merges here first)
      ├── feature/database-setup
      ├── feature/model-layer
      ├── feature/dao-layer
      ├── feature/login-and-ui-base
      ├── feature/hospital-admin
      ├── feature/doctor
      ├── feature/lab-technician
      ├── feature/lab-admin
      ├── feature/dashboards
      └── docs/readme-and-screenshots
```

## The commands you repeat for every feature

```bash
git checkout develop
git pull origin develop               # skip on the very first feature
git checkout -b feature/<name>        # 1. create the branch

# ...add the files for one part...
git add <files>
git commit -m "Clear message"        # 2. commit (repeat 2-4 times per branch)
git push -u origin feature/<name>     # 3. push

# 4. On GitHub: open a Pull Request feature/<name> → develop, then "Merge pull request"
#    (Pull Requests are good evidence for graders.)
```

## Step-by-step plan (what to commit where)

### Step 0: first commit on `main`
```bash
git add README.md .gitignore pom.xml
git commit -m "Initial commit: project setup with Maven and README"
git push -u origin main
git checkout -b develop
git push -u origin develop
```

### Step 1: `feature/database-setup`
| Commit | Files |
|---|---|
| `Add Docker Compose for MySQL 8 database` | `docker-compose.yml` |
| `Add database schema for enterprises, users, patients and work requests` | `db/schema.sql` (tables only) |
| `Add sample data for demo accounts and patients` | `db/schema.sql` (the INSERT part) |
| `Add JDBC connection class` | `db/DBConnection.java` |

### Step 2: `feature/model-layer`
| Commit | Files |
|---|---|
| `Add enums for roles, request types and statuses` | `model/RoleType`, `RequestType`, `RequestStatus`, `EnterpriseType` |
| `Add organization hierarchy` | `model/organization/*` |
| `Add enterprise hierarchy with Hospital and Lab` | `model/enterprise/*`, `model/EcoSystem` |
| `Add UserAccount and Patient models` | `model/UserAccount`, `model/Patient` |
| `Add work request hierarchy with 4 request types` | `model/workrequest/*` |

### Step 3: `feature/dao-layer`
| Commit | Files |
|---|---|
| `Add custom exceptions and GenericDAO interface` | `exception/*`, `dao/GenericDAO`, `dao/DAOUtil` |
| `Add password hashing and input validation` | `util/*` |
| `Add EnterpriseDAO and UserAccountDAO` | `dao/EnterpriseDAO`, `dao/UserAccountDAO` |
| `Add PatientDAO with CRUD methods` | `dao/PatientDAO` |
| `Add WorkRequestDAO with queues and transactions` | `dao/WorkRequestDAO` |

### Step 4: `feature/login-and-ui-base`
| Commit | Files |
|---|---|
| `Add shared UI styles and helpers` | `ui/common/UIStyle`, `UIUtil`, `FormBuilder`, `Refreshable`, `StatusCellRenderer` |
| `Add reusable work area and request list components` | `ui/common/WorkAreaPanel`, `RequestListPage` |
| `Add role hierarchy` | `model/role/*` |
| `Add login screen and main window` | `ui/LoginFrame`, `ui/MainFrame`, `Main` |

### Step 5: `feature/hospital-admin`
| Commit | Files |
|---|---|
| `Add staff account management (CRUD)` | `ui/common/StaffManagementPanel` |
| `Add patient registration with CRUD` | `ui/hospitaladmin/PatientManagementPage` |
| `Add patient assignment requests` | `ui/hospitaladmin/AssignmentRequestsPage`, `HospitalAdminWorkArea` |

### Step 6: `feature/doctor`
| Commit | Files |
|---|---|
| `Doctor can accept or reject assigned patients` | `ui/doctor/DoctorAssignmentsPage` |
| `Doctor can order lab tests from partner labs` | `ui/doctor/DoctorPatientsPage`, `DoctorLabOrdersPage` |
| `Doctor can review lab results` | `ui/doctor/DoctorLabResultsPage`, `DoctorWorkArea` |

### Step 7: `feature/lab-technician`
| Commit | Files |
|---|---|
| `Technician can claim tests from the shared queue` | `ui/labtech/TestQueuePage` |
| `Technician can send equipment requests` | `ui/labtech/EquipmentRequestPage`, `LabTechnicianWorkArea` |

### Step 8: `feature/lab-admin`
| Commit | Files |
|---|---|
| `Lab admin can approve or reject equipment requests` | `ui/labadmin/EquipmentApprovalPage` |
| `Lab admin can view all lab tests` | `ui/labadmin/LabTestsOverviewPage`, `LabAdminWorkArea` |

### Step 9: `feature/dashboards`
| Commit | Files |
|---|---|
| `Add bar chart and dashboard components` | `ui/common/BarChartPanel`, `DashboardPanel` |
| `Add hospital and lab dashboards` | `ui/hospitaladmin/HospitalDashboardPage`, `ui/labadmin/LabDashboardPage` |

After this step, merge `develop` into `main` (Pull Request `develop → main`). The full app now runs.

> The app only compiles completely once all feature branches are merged, because the role classes point to the
> screens. That is normal: graders look at the history of features, not at whether every middle commit runs.

### Step 10: `docs/readme-and-screenshots`
| Commit | Files |
|---|---|
| `Add class, use case and ER diagrams to README` | `README.md` |
| `Add application screenshots` | `screenshots/app/*.png` |
| `Add database CRUD screenshots` | `screenshots/db-crud/*.png` |
| `Add presentation outline` | `docs/*` |

Then merge into `develop` and `develop` into `main` one last time.

### Bug fixes and improvements
If you find a bug while testing, fix it on its own branch:
```bash
git checkout develop
git checkout -b fix/<short-name>         # for example fix/empty-age-validation
git commit -am "Fix crash when age field is empty"
git push -u origin fix/<short-name>
```
Real fix branches are good evidence that you tested the app.

## Screenshots to take

**`screenshots/app/`**: `01-login.png`, `02-hospital-dashboard.png`, `03-patients.png`, `04-doctors.png`,
`05-assignment-requests.png`, `06-doctor-assignments.png`, `07-doctor-order-test.png`, `08-doctor-lab-orders.png`,
`09-doctor-results.png`, `10-lab-test-queue.png`, `11-enter-result.png`, `12-equipment-request.png`,
`13-lab-dashboard.png`, `14-equipment-approval.png`, `15-validation-message.png`

**`screenshots/db-crud/`** (MySQL Workbench, run `SELECT * FROM <table>;` before and after each action):

| File | Action in the app | Table |
|---|---|---|
| `create-patient-before.png` / `-after.png` | Register a patient | `patient` |
| `read-patients.png` | Same rows as the app table | `patient` |
| `update-patient-before.png` / `-after.png` | Change a phone number | `patient` |
| `delete-patient-before.png` / `-after.png` | Delete a patient | `patient` |
| `create-user.png`, `update-user.png`, `delete-user.png` | Doctor or technician account CRUD | `user_account` |
| `work-request-lab-test.png` | Doctor orders a test (new PENDING row) | `work_request` |
| `work-request-result.png` | Technician sends result (COMPLETED + new TEST_RESULT row) | `work_request` |

## Submission checklist
- [ ] Repo is public (or shared with the instructor)
- [ ] Many commits on several branches, merged with Pull Requests
- [ ] README has setup steps, diagrams and demo accounts
- [ ] All app screenshots in `screenshots/app`
- [ ] All CRUD screenshots in `screenshots/db-crud`
- [ ] Repo link submitted on Canvas before the deadline
