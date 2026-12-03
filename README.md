# Student Attendance Management System

A Java 21, Spring Boot and Vaadin web application for administrators, faculty and students.

## Implemented roles and features

### Administrator
- Creates faculty and additional administrator logins in **Manage Accounts**.
- Registers students and creates each student's login username and initial password in **Student Registration**.
- Creates subjects and assigns each subject to a faculty username in **Manage Subjects**.
- Creates class periods in **Timetable** (day, subject, start/end time and room).

### Faculty
- Sees only subjects assigned to their faculty username.
- Can mark attendance only for students matching that subject's branch and semester.
- Attendance is stored by **student + subject + date**, so a student can have separate attendance for multiple subjects on the same day.
- Attendance marking is checked against the subject's timetable. The configured window is the first 10 minutes after the scheduled class start time.

### Student
- Cannot mark or edit attendance.
- Sees only their own attendance records and subject-wise attendance percentages.
- Sees timetable entries matching their registered branch and semester.

## First administrator account

For security, the application does **not** create a public default administrator account or ship with a known password. Set these environment variables **before the first application start**:

- `APP_ADMIN_USERNAME` — administrator username (for example `admin`)
- `APP_ADMIN_PASSWORD` — a unique password of at least 12 characters

The account is created once if it does not already exist. Keep these values private. Do not commit real passwords, database credentials or `.env` files to GitHub.

For a local Windows PowerShell session, set them before starting the app:

```powershell
$env:APP_ADMIN_USERNAME="admin"
$env:APP_ADMIN_PASSWORD="Choose-A-Unique-Long-Password"
.\mvnw.cmd spring-boot:run
```

## Run locally in VS Code

Requirements: JDK 21 and an internet connection for Maven to download dependencies on the first build.

1. Open this project folder (the folder containing `pom.xml`) in VS Code.
2. Open **Terminal → New Terminal**.
3. Set the two administrator environment variables as shown above.
4. Run `mvnw.cmd spring-boot:run` in Command Prompt (or `./mvnw spring-boot:run` in Git Bash).
5. Open `http://localhost:8082` in a browser.

The default local database is a file-based H2 database under `data/`. It is intended for local development, not for multiple hosted application instances.

## Deploy publicly with PostgreSQL

GitHub stores the source code; it does not run this Spring Boot application. Deploy the application using a Docker-capable host (for example Render) and attach a persistent PostgreSQL database.

Configure these environment variables in the hosting dashboard:

- `APP_ADMIN_USERNAME`
- `APP_ADMIN_PASSWORD` (12+ characters, unique)
- `SPRING_DATASOURCE_URL` (JDBC PostgreSQL URL, starting with `jdbc:postgresql://`)
- `SPRING_DATASOURCE_DRIVER` = `org.postgresql.Driver`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

The hosting platform supplies `PORT`; the application listens on it. Never use the local H2 database for a public multi-user deployment. Create the PostgreSQL database and configure its credentials before first deployment. After deployment, test administrator, faculty and student accounts separately.

## Important deployment and security notes

- Use HTTPS through the hosting provider.
- Use a unique administrator password and rotate temporary faculty/student passwords after distributing them.
- Back up the PostgreSQL database.
- The timetable check uses the server's local timezone. Configure the host timezone to the institution's timezone before using attendance windows.
- This project uses `spring.jpa.hibernate.ddl-auto=update` for starter-project convenience. For a production institution, add versioned database migrations and review access/security requirements before real student data is entered.
- Existing attendance data created by the older version did not include a subject. The new schema is subject-specific. Start with a fresh database for the upgraded version or plan a reviewed data migration; do not point this version at the old database and assume historical records will be converted automatically.

## Repository contents

- `src/main/java/com/example/attendance/` — Java entities, repositories, services and Vaadin views
- `src/main/resources/application.properties` — database and server configuration
- `Dockerfile` — container build for hosting
- `.env.example` — names of environment settings (contains placeholders only)
