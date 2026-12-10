# Presentation and demo outline (10-15 minutes)

## Slides (about 6 minutes)

1. **Title**: CareBridge, Hospital & Lab Network. Your name, course, date.
2. **Problem**: paper/phone/fax communication between doctors and labs, lost orders, slow results, no visibility.
3. **Solution**: one platform where every hand-off is a tracked work request with a status.
4. **Players and their contributions**: hospital (patients, doctors, decisions) and labs (equipment, specialists,
   results). Explain why neither can deliver the value alone.
5. **Roles**: Hospital Admin and Lab Admin (admins), Doctor and Lab Technician (normal users).
6. **Work requests**: the table with the 4 requests, highlight the 2 cross-enterprise ones.
7. **Use case diagram**
8. **Class diagram**: point out abstract classes, inheritance, polymorphism (`createWorkArea`), `GenericDAO<T>`.
9. **Data model**: the 4 tables and how `work_request` stores all request types (single-table inheritance).
10. **Technology**: Java Swing, MySQL 8 in Docker, JDBC, Maven, Git/GitHub.
11. **Implementation highlights**: transactions (commit/rollback), safe claiming from a shared queue, validation,
    no-crash error handling.

## Live demo script (about 7 minutes)

Have Docker running and MySQL Workbench open on the `carebridge_db` schema before you start.

1. **Login as `hadmin`**: show the dashboard numbers and chart.
2. **Patients tab**: register a new patient (CREATE). Show the row in Workbench.
   Edit the phone (UPDATE). Show Workbench. Try an empty age to show validation.
3. Select the new patient, choose **Dr. Sarah Lee**, click **Send assignment request** (work request 1).
4. **Sign out, login as `doctor1`**: accept the patient. The patient appears in **My patients**.
5. Order a **Lipid Panel** from **Precision Diagnostics Lab** (work request 2, cross-enterprise).
   Show the new PENDING row in `work_request`.
6. **Login as `labtech1`**: accept the test, enter a result (work request 3, cross-enterprise).
   Show in Workbench: the LAB_TEST row is COMPLETED and a new TEST_RESULT row exists.
7. Send an **Equipment request** (work request 4).
8. **Login as `labadmin`**: approve it, show the lab dashboard, then create and delete a technician (CREATE, DELETE).
9. **Login as `doctor1`**: open **Lab results**, double-click to read the result, mark it reviewed.
10. Back in the hospital admin, show the patient DELETE and the row disappearing in Workbench.

## Likely questions and short answers

- *Why a single table for work requests?* All requests share most fields; `request_type` maps each row to the right
  Java subclass, so queues and status tracking work the same for every type.
- *What happens if two technicians accept the same test?* The update only succeeds when `receiver_id IS NULL`, so the
  second one gets a friendly "already accepted" message.
- *How do you avoid crashes?* Every button action runs through `UIUtil.safely`, inputs are validated before any SQL,
  and SQL errors are converted into clear messages.
- *How are passwords stored?* As SHA-256 hashes, never in plain text.
