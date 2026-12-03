# Upload the upgraded project to your existing GitHub repository

1. Download `StudentAttendanceProject_Upgraded.zip` and extract it.
2. Open the extracted folder. You should see `pom.xml`, `mvnw.cmd`, `src`, `Dockerfile` and `README.md` directly inside it.
3. Open your local GitHub repository folder: `Documents\GitHub\StudentAttendanceProject`.
4. Copy the **contents** of the extracted upgraded folder into `StudentAttendanceProject` (do not copy an extra enclosing folder). If Windows asks whether to replace `.gitignore` or `README.md`, choose **Replace**.
5. Open GitHub Desktop. It should show many changed/new files under **Changes**.
6. In the Summary field enter: `Upgrade attendance with subjects and timetable`.
7. Click **Commit to main**, then click **Push origin**.
8. Refresh the GitHub repository page and confirm the Java project files, including `pom.xml` and `src`, are visible.

Do not upload `.env` files, real passwords, database files, or student data. The included `.env.example` contains placeholders only.

The GitHub repository is only the source-code location. The app becomes a live website only after deployment to a Java/Docker host with a persistent PostgreSQL database. Follow the deployment notes in `README.md` and set the administrator/database environment variables in the hosting dashboard; never place those secrets in GitHub.
